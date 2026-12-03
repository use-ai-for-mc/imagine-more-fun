package com.chenweikeng.imf.mixin;

import com.chenweikeng.imf.nra.GameState;
import com.chenweikeng.imf.nra.NotRidingAlertClient;
import com.chenweikeng.imf.nra.config.HideCrosshairMode;
import com.chenweikeng.imf.nra.config.ModConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class NraGuiMixin {
  @Shadow @Final private Minecraft minecraft;

  @Inject(
      at = @At("HEAD"),
      method =
          "displayScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/scores/Objective;)V",
      cancellable = true)
  private void imf$onRenderScoreboardSidebar(
      GuiGraphicsExtractor context, Objective objective, CallbackInfo ci) {
    if (!NotRidingAlertClient.isImagineFunServer()) {
      return;
    }
    if (ModConfig.currentSetting.hideScoreboard) {
      ci.cancel();
    }
  }

  @Inject(
      at = @At("HEAD"),
      method =
          "extractChat(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
      cancellable = true)
  private void imf$onRenderChat(
      GuiGraphicsExtractor context, DeltaTracker tickCounter, CallbackInfo ci) {
    if (!NotRidingAlertClient.isImagineFunServer()) {
      return;
    }
    if (ModConfig.currentSetting.hideChat) {
      ci.cancel();
    }
  }

  @Inject(at = @At("HEAD"), method = "extractPlayerHealth", cancellable = true)
  private void imf$onRenderPlayerHealth(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
    if (!NotRidingAlertClient.isImagineFunServer()) {
      return;
    }
    if (GameState.getInstance().isMonkeyAttached() || ModConfig.currentSetting.hideHealth) {
      ci.cancel();
    }
  }

  @Inject(at = @At("HEAD"), method = "extractVehicleHealth", cancellable = true)
  private void imf$onRenderVehicleHealth(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
    if (!NotRidingAlertClient.isImagineFunServer()) {
      return;
    }
    if (GameState.getInstance().isMonkeyAttached() || ModConfig.currentSetting.hideHealth) {
      ci.cancel();
    }
  }

  @Inject(at = @At("HEAD"), method = "extractItemHotbar", cancellable = true)
  private void imf$onRenderItemHotbar(
      GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
    if (!NotRidingAlertClient.isImagineFunServer()) {
      return;
    }
    if (ModConfig.currentSetting.hideHotbar) {
      ci.cancel();
    }
  }

  @Redirect(
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"),
      method = "extractHotbarAndDecorations")
  private void imf$redirectRenderExperienceLevel(
      GuiGraphicsExtractor guiGraphics, net.minecraft.client.gui.Font font, int level) {
    if (!NotRidingAlertClient.isImagineFunServer()
        || !ModConfig.currentSetting.hideExperienceLevel) {
      Component text = Component.translatable("gui.experience.level", level);
      int x = (guiGraphics.guiWidth() - font.width(text)) / 2;
      int y = guiGraphics.guiHeight() - 24 - 9 - 2;
      guiGraphics.text(font, text, x + 1, y, 0xFF000000, false);
      guiGraphics.text(font, text, x - 1, y, 0xFF000000, false);
      guiGraphics.text(font, text, x, y + 1, 0xFF000000, false);
      guiGraphics.text(font, text, x, y - 1, 0xFF000000, false);
      guiGraphics.text(font, text, x, y, 0xFF80FF20, false);
    }
  }

  @Inject(at = @At("HEAD"), method = "extractCrosshair", cancellable = true)
  private void imf$onRenderCrosshair(
      GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
    if (!NotRidingAlertClient.isImagineFunServer()) {
      return;
    }
    HideCrosshairMode hideMode = ModConfig.currentSetting.hideCrosshairMode;
    if (hideMode == HideCrosshairMode.ALWAYS) {
      ci.cancel();
      return;
    }
    if (hideMode == HideCrosshairMode.ONLY_WHEN_RIDING
        && minecraft.player != null
        && minecraft.player.isPassenger()) {
      ci.cancel();
    }
  }
}
