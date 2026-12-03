package com.chenweikeng.imf.mixin;

import com.chenweikeng.imf.nra.NotRidingAlertClient;
import com.chenweikeng.imf.nra.audio.OpenAudioMcService;
import com.chenweikeng.imf.nra.config.ModConfig;
import com.chenweikeng.imf.nra.handler.HibernationHandler;
import com.chenweikeng.imf.nra.handler.ReminderHandler;
import com.chenweikeng.imf.nra.ride.LastRideHolder;
import com.chenweikeng.imf.nra.ride.RideCountManager;
import com.chenweikeng.imf.nra.ride.RideName;
import com.chenweikeng.imf.nra.session.SessionTracker;
import com.chenweikeng.imf.pim.PimClient;
import com.chenweikeng.imf.pim.hoarder.PinHoarderHelper;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatListener.class)
public class NraChatListenerMixin {
  private static final String RIDE_OVERVIEW_MARKER = "<<-----------| Ride Overview |----------->>";
  private static final String ATTRACTION_OVERVIEW_MARKER =
      "<<-----------| Attraction Overview |----------->>";
  private static final Pattern AUDIO_VOLUME_CHANGED =
      Pattern.compile("Your volume has been changed to (\\d{1,3})%");

  @Inject(at = @At("HEAD"), method = "handleSystemMessage", cancellable = true)
  private void imf$onGameMessage(Component message, boolean overlay, CallbackInfo ci) {
    if (!NotRidingAlertClient.isImagineFunServer()) {
      return;
    }
    if (message == null) return;

    String msg = message.getString();

    Matcher volumeChanged = AUDIO_VOLUME_CHANGED.matcher(msg);
    if (volumeChanged.find()) {
      OpenAudioMcService.getInstance()
          .onServerVolumeChanged(Integer.parseInt(volumeChanged.group(1)));
    }

    if (ModConfig.currentSetting.hideLovePotionMessages && msg.contains(": §d§o")) {
      ci.cancel();
      return;
    }

    if (msg.equals("You are now connected with the audio client!")) {
      ReminderHandler.getInstance().setAudioConnected(true);
      OpenAudioMcService audioService = OpenAudioMcService.getInstance();
      if (audioService.shouldManageServerAudioEvents()) {
        audioService.onServerConfirmedConnection();
      }
      return;
    }
    if (msg.equals("You are already connected to the web client")) {
      OpenAudioMcService audioService = OpenAudioMcService.getInstance();
      if (audioService.shouldManageServerAudioEvents()) {
        // May be benign (we're genuinely connected) or a desync (server holds the old
        // session while our webview lost it). The service decides and recovers.
        CompletableFuture.runAsync(audioService::onServerAlreadyConnected);
      } else {
        ReminderHandler.getInstance().setAudioConnected(true);
      }
      return;
    }
    if (msg.equals("Your audio session has been ended")) {
      ReminderHandler.getInstance().setAudioConnected(false);
      OpenAudioMcService audioService = OpenAudioMcService.getInstance();
      if (audioService.shouldManageServerAudioEvents()) {
        // Session teardown waits for the helper process to exit and must not hold up the render
        // thread's input loop.
        CompletableFuture.runAsync(audioService::onServerEndedSession);
      }
      return;
    }
    if (msg.equals("    + Audio Boost (x1.25)")) {
      ReminderHandler.getInstance().setAudioConnected(true);
      OpenAudioMcService audioService = OpenAudioMcService.getInstance();
      if (audioService.shouldManageServerAudioEvents()) {
        audioService.onServerConfirmedConnection();
      }
      return;
    }

    // Check for OpenAudioMC session URLs in ClickEvents.
    // connect() is run async because WebViewBridge.start() can wait up to 30s for a cold WKWebView.
    // The service reserves startup state under a short lock, then performs that wait lock-free so
    // render-thread chat and input handling remain responsive.
    if (OpenAudioMcService.getInstance().shouldManageServerAudioEvents()) {
      String sessionUrl = OpenAudioMcService.extractSessionUrl(message);
      if (sessionUrl != null) {
        CompletableFuture.runAsync(() -> OpenAudioMcService.getInstance().connect(sessionUrl));
      }
    }

    // Detect Pin Hoarder trade completion (coin pickup message)
    // Format: " + (8x Common) Kingdom Coin" or similar
    if (PimClient.isImagineFunServer() && msg.startsWith(" + (") && msg.contains("Kingdom Coin")) {
      SessionTracker.getInstance().onPinHoarderTrade();
      PinHoarderHelper.onTradeCompleted();
    }

    if (!msg.contains(RIDE_OVERVIEW_MARKER) && !msg.contains(ATTRACTION_OVERVIEW_MARKER)) return;

    RideName lastRide = LastRideHolder.getLastRide();
    if (lastRide == null) {
      return;
    }
    if (lastRide == RideName.UNKNOWN) {
      return;
    }

    RideCountManager countManager = RideCountManager.getInstance();
    int current = countManager.getRideCount(lastRide);
    countManager.updateRideCount(lastRide, current + 1);

    SessionTracker.getInstance().onRideCompleted(lastRide);

    HibernationHandler.getInstance().cancelPendingCancellation();
  }
}
