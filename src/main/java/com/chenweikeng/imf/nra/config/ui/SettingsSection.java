package com.chenweikeng.imf.nra.config.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

/** A single self-contained layout/interaction block inside the unified IMF settings viewport. */
public interface SettingsSection {
  int measureHeight(Font font, int width);

  void render(
      GuiGraphicsExtractor graphics, Font font, int x, int y, int width, int mouseX, int mouseY);

  default boolean mouseClicked(
      Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
    return false;
  }

  default boolean mouseDragged(
      Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
    return false;
  }

  default void mouseReleased() {}

  default boolean keyPressed(KeyEvent event) {
    return false;
  }

  default boolean charTyped(CharacterEvent event) {
    return false;
  }

  default void clearFocus() {}
}
