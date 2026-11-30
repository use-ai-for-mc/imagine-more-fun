package com.chenweikeng.imf.nra.handler;

import com.chenweikeng.imf.nra.GameState;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLVideo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WindowMinimizeHandler {
  private static final Logger LOGGER = LoggerFactory.getLogger("imaginemorefun/window");
  private static final WindowMinimizeHandler INSTANCE = new WindowMinimizeHandler();
  // Monitor for 15 seconds (300 ticks @ 20tps) after each restore; long enough
  // to catch a click-induced resize/iconify but short enough to avoid log spam.
  private static final int MONITOR_TICKS = 300;
  // If SDL hands us a frame this small in either axis during the post-restore
  // grace window, assume something (deminiaturize animation frame, window-snap
  // to narrow strip, etc.) bogusly shrank us and force the pre-minimize
  // geometry back. 500 comfortably covers both the ~73x175 dock-thumbnail case
  // and the ~208x1022 narrow-strip snap we've seen in practice.
  private static final int SHRINK_THRESHOLD_PX = 500;

  private final WindowRestoreController restoreController = new WindowRestoreController();
  private int monitorTicksLeft = 0;

  private int savedW = -1;
  private int savedH = -1;
  private int savedX = Integer.MIN_VALUE;
  private int savedY = Integer.MIN_VALUE;
  private boolean savedMaximized = false;
  private boolean hasSavedState = false;
  private boolean recoveryAttempted = false;

  private WindowMinimizeHandler() {}

  public static WindowMinimizeHandler getInstance() {
    return INSTANCE;
  }

  public void tickMonitor() {
    if (monitorTicksLeft <= 0 && !restoreController.isPending()) return;
    Minecraft client = Minecraft.getInstance();
    if (client.getWindow() == null) {
      monitorTicksLeft = 0;
      restoreController.cancel();
      return;
    }
    long h = client.getWindow().handle();
    tickRestore(h);
    if (monitorTicksLeft <= 0) return;
    if (hasWindowFlag(h, SDLVideo.SDL_WINDOW_MINIMIZED)) {
      monitorTicksLeft--;
      return;
    }

    int currentW = client.getWindow().getScreenWidth();
    int currentH = client.getWindow().getScreenHeight();
    int currentX = client.getWindow().getX();
    int currentY = client.getWindow().getY();

    if (!recoveryAttempted
        && hasSavedState
        && (currentW < SHRINK_THRESHOLD_PX || currentH < SHRINK_THRESHOLD_PX)) {
      recoveryAttempted = true;
      LOGGER.warn(
          "[monitor] shrink detected {}x{} at ({},{}); restoring to {}x{} at ({},{}) maximized={}",
          currentW,
          currentH,
          currentX,
          currentY,
          savedW,
          savedH,
          savedX,
          savedY,
          savedMaximized);
      int targetW = savedW, targetH = savedH, targetX = savedX, targetY = savedY;
      client.execute(
          () -> {
            SDLVideo.SDL_SetWindowPosition(h, targetX, targetY);
            SDLVideo.SDL_SetWindowSize(h, targetW, targetH);
            if (!hasWindowFlag(h, SDLVideo.SDL_WINDOW_FULLSCREEN)) {
              SDLVideo.SDL_MaximizeWindow(h);
            }
          });
    }

    monitorTicksLeft--;
  }

  public void minimizeWindow() {
    restoreController.cancel();
    monitorTicksLeft = 0;
    Minecraft client = Minecraft.getInstance();
    if (client.getWindow() == null) {
      return;
    }

    long handle = client.getWindow().handle();
    boolean isMinimized = hasWindowFlag(handle, SDLVideo.SDL_WINDOW_MINIMIZED);

    if (!isMinimized) {
      savedW = client.getWindow().getScreenWidth();
      savedH = client.getWindow().getScreenHeight();
      savedX = client.getWindow().getX();
      savedY = client.getWindow().getY();
      savedMaximized = hasWindowFlag(handle, SDLVideo.SDL_WINDOW_MAXIMIZED);
      hasSavedState = true;
      client.execute(
          () -> {
            SDLVideo.SDL_MinimizeWindow(handle);
          });
    }
  }

  public void requestAttention() {
    if (restoreController.isPending()) return;
    Minecraft client = Minecraft.getInstance();
    if (client.getWindow() == null) {
      return;
    }

    long handle = client.getWindow().handle();
    boolean isMinimized = hasWindowFlag(handle, SDLVideo.SDL_WINDOW_MINIMIZED);

    if (!isMinimized) {
      client.execute(
          () -> {
            long h = client.getWindow().handle();
            SDLVideo.SDL_RaiseWindow(h);
            SDLVideo.SDL_FlashWindow(h, SDLVideo.SDL_FLASH_UNTIL_FOCUSED);
          });
    }
  }

  public void restoreWindow() {
    restoreWindow("unspecified");
  }

  public void restoreWindow(String reason) {
    Minecraft client = Minecraft.getInstance();
    client.execute(
        () -> {
          if (client.getWindow() == null || restoreController.isPending()) return;
          long handle = client.getWindow().handle();
          LOGGER.info(
              "Window restore requested (reason={}, iconified={}, focused={}, maximized={})",
              reason,
              hasWindowFlag(handle, SDLVideo.SDL_WINDOW_MINIMIZED),
              hasWindowFlag(handle, SDLVideo.SDL_WINDOW_INPUT_FOCUS),
              hasWindowFlag(handle, SDLVideo.SDL_WINDOW_MAXIMIZED));
          recoveryAttempted = false;
          monitorTicksLeft = MONITOR_TICKS;
          GameState.getInstance().setWindowRestoreGrace(60);
          ReminderHandler.getInstance().resetAudioReminderTimer();
          restoreController.start(monotonicMillis());
          SDLVideo.SDL_FlashWindow(handle, SDLVideo.SDL_FLASH_UNTIL_FOCUSED);
          tickRestore(handle);
        });
  }

  private static long monotonicMillis() {
    return System.nanoTime() / 1_000_000L;
  }

  private void tickRestore(long handle) {
    if (!restoreController.isPending()) return;
    WindowRestoreController.Result result =
        restoreController.tick(
            monotonicMillis(),
            new WindowRestoreController.WindowAccess() {
              public boolean isIconified() {
                return hasWindowFlag(handle, SDLVideo.SDL_WINDOW_MINIMIZED);
              }

              public boolean isVisible() {
                return !hasWindowFlag(handle, SDLVideo.SDL_WINDOW_HIDDEN);
              }

              public boolean isMaximized() {
                return hasWindowFlag(handle, SDLVideo.SDL_WINDOW_MAXIMIZED);
              }

              public boolean isFocused() {
                return hasWindowFlag(handle, SDLVideo.SDL_WINDOW_INPUT_FOCUS);
              }

              public boolean isFullscreen() {
                return hasWindowFlag(handle, SDLVideo.SDL_WINDOW_FULLSCREEN);
              }

              public void restore() {
                SDLVideo.SDL_RestoreWindow(handle);
              }

              public void show() {
                SDLVideo.SDL_ShowWindow(handle);
              }

              public void maximize() {
                SDLVideo.SDL_MaximizeWindow(handle);
              }

              public void focus() {
                SDLVideo.SDL_RaiseWindow(handle);
              }
            });
    if (result == WindowRestoreController.Result.SUCCEEDED) {
      LOGGER.info("Window restore confirmed (visible, focused, maximized or fullscreen)");
    } else if (result == WindowRestoreController.Result.TIMED_OUT) {
      LOGGER.warn(
          "Window restore timed out (iconified={}, visible={}, focused={}, maximized={})",
          hasWindowFlag(handle, SDLVideo.SDL_WINDOW_MINIMIZED),
          !hasWindowFlag(handle, SDLVideo.SDL_WINDOW_HIDDEN),
          hasWindowFlag(handle, SDLVideo.SDL_WINDOW_INPUT_FOCUS),
          hasWindowFlag(handle, SDLVideo.SDL_WINDOW_MAXIMIZED));
    }
  }

  private static boolean hasWindowFlag(long handle, long flag) {
    return (SDLVideo.SDL_GetWindowFlags(handle) & flag) != 0;
  }

  public void reset() {
    restoreController.cancel();
    monitorTicksLeft = 0;
    hasSavedState = false;
  }
}
