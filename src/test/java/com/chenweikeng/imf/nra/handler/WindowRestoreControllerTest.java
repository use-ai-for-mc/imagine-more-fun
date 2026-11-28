package com.chenweikeng.imf.nra.handler;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class WindowRestoreControllerTest {
  @Test
  void waitsForDeminiaturizationBeforeMaximizingAndFocusing() {
    WindowRestoreController controller = new WindowRestoreController();
    FakeWindow window = new FakeWindow();
    window.iconified = true;
    window.visible = false;
    controller.start(0);
    assertEquals(WindowRestoreController.Result.ATTEMPTED, controller.tick(0, window));
    assertEquals(List.of("restore"), window.calls);
    // A restore request alone does not mean the platform completed the animation.
    assertEquals(WindowRestoreController.Result.WAITING, controller.tick(100, window));
    window.iconified = false;
    window.visible = true;
    controller.tick(200, window);
    assertEquals(List.of("restore", "maximize", "focus"), window.calls);
    window.maximized = true;
    window.focused = true;
    assertEquals(WindowRestoreController.Result.SUCCEEDED, controller.tick(250, window));
    assertFalse(controller.isPending());
  }

  @Test
  void retriesWhenVisibleWindowDidNotReceiveFocus() {
    WindowRestoreController controller = new WindowRestoreController();
    FakeWindow window = new FakeWindow();
    window.maximized = true;
    controller.start(0);
    controller.tick(0, window);
    controller.tick(200, window);
    assertEquals(List.of("focus", "focus"), window.calls);
    window.focused = true;
    assertEquals(WindowRestoreController.Result.SUCCEEDED, controller.tick(250, window));
    // Do not steal focus again if the user switches away after a successful restore.
    window.focused = false;
    assertEquals(WindowRestoreController.Result.IDLE, controller.tick(400, window));
    assertEquals(2, window.calls.size());
  }

  @Test
  void showsHiddenWindowAndDoesNotUnmaximizeAnAlreadyMaximizedWindow() {
    WindowRestoreController controller = new WindowRestoreController();
    FakeWindow window = new FakeWindow();
    window.visible = false;
    window.maximized = true;
    controller.start(0);
    controller.tick(0, window);
    assertEquals(List.of("show", "focus"), window.calls);
  }

  @Test
  void maximizesEvenWhenRestoringAnUnminimizedWindow() {
    WindowRestoreController controller = new WindowRestoreController();
    FakeWindow window = new FakeWindow();
    window.focused = true;
    controller.start(0);
    controller.tick(0, window);
    assertEquals(List.of("maximize", "focus"), window.calls);
    assertTrue(controller.isPending());
  }

  @Test
  void leavesFullscreenModeIntact() {
    WindowRestoreController controller = new WindowRestoreController();
    FakeWindow window = new FakeWindow();
    window.fullscreen = true;
    controller.start(0);
    controller.tick(0, window);
    assertEquals(List.of("focus"), window.calls);
    window.focused = true;
    assertEquals(WindowRestoreController.Result.SUCCEEDED, controller.tick(50, window));
  }

  @Test
  void repeatedRequestsDoNotExtendTimeoutAndCancellationStopsRetries() {
    WindowRestoreController controller = new WindowRestoreController();
    FakeWindow window = new FakeWindow();
    controller.start(0);
    controller.tick(0, window);
    controller.start(2900);
    assertEquals(WindowRestoreController.Result.TIMED_OUT, controller.tick(3000, window));
    assertFalse(controller.isPending());
    assertEquals(WindowRestoreController.Result.IDLE, controller.tick(3200, window));
    controller.start(4000);
    controller.cancel();
    assertEquals(WindowRestoreController.Result.IDLE, controller.tick(4200, window));
    assertEquals(List.of("maximize", "focus"), window.calls);
  }

  private static final class FakeWindow implements WindowRestoreController.WindowAccess {
    boolean iconified;
    boolean visible = true;
    boolean maximized;
    boolean focused;
    boolean fullscreen;
    final List<String> calls = new ArrayList<>();

    public boolean isIconified() {
      return iconified;
    }

    public boolean isVisible() {
      return visible;
    }

    public boolean isMaximized() {
      return maximized;
    }

    public boolean isFocused() {
      return focused;
    }

    public boolean isFullscreen() {
      return fullscreen;
    }

    public void restore() {
      calls.add("restore");
    }

    public void show() {
      calls.add("show");
    }

    public void maximize() {
      calls.add("maximize");
    }

    public void focus() {
      calls.add("focus");
    }
  }
}
