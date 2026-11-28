package com.chenweikeng.imf.nra.handler;

/** Confirms asynchronous window restoration, with a bounded retry window. */
final class WindowRestoreController {
  static final long RETRY_INTERVAL_MS = 200;
  static final long TIMEOUT_MS = 3000;

  interface WindowAccess {
    boolean isIconified();

    boolean isVisible();

    boolean isMaximized();

    boolean isFocused();

    boolean isFullscreen();

    void restore();

    void show();

    void maximize();

    void focus();
  }

  enum Result {
    IDLE,
    WAITING,
    ATTEMPTED,
    SUCCEEDED,
    TIMED_OUT
  }

  private boolean pending;
  private long startedAtMs;
  private long nextAttemptAtMs;

  void start(long nowMs) {
    if (pending) return;
    pending = true;
    startedAtMs = nowMs;
    nextAttemptAtMs = nowMs;
  }

  boolean isPending() {
    return pending;
  }

  void cancel() {
    pending = false;
  }

  Result tick(long nowMs, WindowAccess window) {
    if (!pending) return Result.IDLE;
    if (!window.isIconified()
        && window.isVisible()
        && (window.isFullscreen() || window.isMaximized())
        && window.isFocused()) {
      pending = false;
      return Result.SUCCEEDED;
    }
    if (nowMs - startedAtMs >= TIMEOUT_MS) {
      pending = false;
      return Result.TIMED_OUT;
    }
    if (nowMs < nextAttemptAtMs) return Result.WAITING;
    nextAttemptAtMs = nowMs + RETRY_INTERVAL_MS;

    if (window.isIconified()) {
      // Cocoa deminiaturization may finish after this call. Focus on a later tick,
      // once the window is actually visible, rather than during its animation.
      window.restore();
    } else {
      if (!window.isVisible()) window.show();
      if (!window.isFullscreen() && !window.isMaximized()) window.maximize();
      window.focus();
    }
    return Result.ATTEMPTED;
  }
}
