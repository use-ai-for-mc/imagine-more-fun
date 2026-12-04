package com.chenweikeng.imf.nra.config.ui;

import com.chenweikeng.imf.nra.config.ModConfig;
import com.chenweikeng.imf.nra.config.SortingRules;
import com.chenweikeng.imf.nra.ride.RideCountManager;
import com.chenweikeng.imf.nra.ride.RideName;
import com.chenweikeng.imf.nra.ride.SeasonalRideSchedule;
import com.chenweikeng.imf.nra.ride.ServerRideAvailability;
import com.chenweikeng.imf.nra.strategy.RideGoal;
import com.chenweikeng.imf.nra.strategy.StrategyCalculator;
import com.chenweikeng.imf.nra.strategy.StrategyHudBase;
import com.chenweikeng.imf.nra.util.TimeFormatUtil;
import com.mojang.blaze3d.platform.InputConstants;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

/** Reusable flat-card UI sections for {@link ImfSettingsScreen}. */
public final class SettingsControls {
  private static final int LINE_HEIGHT = 11;
  private static final int MOD_CTRL_OR_CMD = 2 | 8; // GLFW_MOD_CONTROL | GLFW_MOD_SUPER

  private SettingsControls() {}

  // ---- Card container ----

  public static final class CardSection implements SettingsSection {
    private static final int PAD_X = 12;
    private static final int PAD_Y = 10;
    private static final int ITEM_GAP = 10;

    private final String title;
    private final String subtitle;
    private final List<SettingsSection> children;

    public CardSection(String title, String subtitle, List<SettingsSection> children) {
      this.title = title;
      this.subtitle = subtitle;
      this.children = children;
    }

    @Override
    public int measureHeight(Font font, int width) {
      int innerW = Math.max(40, width - PAD_X * 2);
      int h = PAD_Y;
      if (title != null && !title.isEmpty()) {
        h += LINE_HEIGHT + 2;
      }
      if (subtitle != null && !subtitle.isEmpty()) {
        h += wrappedHeight(font, subtitle, innerW) + 4;
      }
      if ((title != null && !title.isEmpty()) || (subtitle != null && !subtitle.isEmpty())) {
        h += 5; // divider + breathing room
      }
      for (int i = 0; i < children.size(); i++) {
        if (i > 0) {
          h += ITEM_GAP;
        }
        h += children.get(i).measureHeight(font, innerW);
      }
      return h + PAD_Y;
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      int totalH = measureHeight(font, width);
      SettingsTheme.drawRect(
          g, x, y, width, totalH, SettingsTheme.CARD_BG, SettingsTheme.CARD_BORDER);

      int innerX = x + PAD_X;
      int innerW = Math.max(40, width - PAD_X * 2);
      int curY = y + PAD_Y;

      if (title != null && !title.isEmpty()) {
        g.text(
            font,
            Component.literal(title).withStyle(s -> s.withBold(true)),
            innerX,
            curY,
            SettingsTheme.TEXT_PRIMARY,
            false);
        curY += LINE_HEIGHT + 2;
      }
      if (subtitle != null && !subtitle.isEmpty()) {
        curY =
            drawWrapped(g, font, subtitle, innerX, curY, innerW, SettingsTheme.TEXT_SECONDARY) + 4;
      }
      if ((title != null && !title.isEmpty()) || (subtitle != null && !subtitle.isEmpty())) {
        g.fill(innerX, curY, innerX + innerW, curY + 1, SettingsTheme.DIVIDER);
        curY += 5;
      }

      for (int i = 0; i < children.size(); i++) {
        if (i > 0) {
          g.fill(
              innerX,
              curY + ITEM_GAP / 2,
              innerX + innerW,
              curY + ITEM_GAP / 2 + 1,
              SettingsTheme.DIVIDER);
          curY += ITEM_GAP;
        }
        SettingsSection child = children.get(i);
        child.render(g, font, innerX, curY, innerW, mouseX, mouseY);
        curY += child.measureHeight(font, innerW);
      }
    }

    @Override
    public boolean mouseClicked(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      int innerX = x + PAD_X;
      int innerW = Math.max(40, width - PAD_X * 2);
      int curY = childStartY(font, y, innerW);
      for (int i = 0; i < children.size(); i++) {
        if (i > 0) {
          curY += ITEM_GAP;
        }
        SettingsSection child = children.get(i);
        int ch = child.measureHeight(font, innerW);
        if (child.mouseClicked(font, innerX, curY, innerW, mouseX, mouseY, button)) {
          return true;
        }
        curY += ch;
      }
      return false;
    }

    @Override
    public boolean mouseDragged(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      int innerX = x + PAD_X;
      int innerW = Math.max(40, width - PAD_X * 2);
      int curY = childStartY(font, y, innerW);
      for (int i = 0; i < children.size(); i++) {
        if (i > 0) {
          curY += ITEM_GAP;
        }
        SettingsSection child = children.get(i);
        if (child.mouseDragged(font, innerX, curY, innerW, mouseX, mouseY, button)) {
          return true;
        }
        curY += child.measureHeight(font, innerW);
      }
      return false;
    }

    @Override
    public void mouseReleased() {
      for (SettingsSection child : children) {
        child.mouseReleased();
      }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
      for (SettingsSection child : children) {
        if (child.keyPressed(event)) {
          return true;
        }
      }
      return false;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
      for (SettingsSection child : children) {
        if (child.charTyped(event)) {
          return true;
        }
      }
      return false;
    }

    @Override
    public void clearFocus() {
      for (SettingsSection child : children) {
        child.clearFocus();
      }
    }

    private int childStartY(Font font, int y, int innerW) {
      int curY = y + PAD_Y;
      if (title != null && !title.isEmpty()) {
        curY += LINE_HEIGHT + 2;
      }
      if (subtitle != null && !subtitle.isEmpty()) {
        curY += wrappedHeight(font, subtitle, innerW) + 4;
      }
      if ((title != null && !title.isEmpty()) || (subtitle != null && !subtitle.isEmpty())) {
        curY += 5;
      }
      return curY;
    }
  }

  // ---- Responsive two-column section ----

  public static final class TwoColumnSection implements SettingsSection {
    private static final int GAP = 10;
    private static final int STACK_THRESHOLD = 380;

    private final List<SettingsSection> left;
    private final List<SettingsSection> right;

    public TwoColumnSection(List<SettingsSection> left, List<SettingsSection> right) {
      this.left = left;
      this.right = right;
    }

    private boolean isStacked(int width) {
      return width < STACK_THRESHOLD;
    }

    @Override
    public int measureHeight(Font font, int width) {
      if (isStacked(width)) {
        int h = measureList(font, left, width);
        if (!left.isEmpty() && !right.isEmpty()) {
          h += GAP;
        }
        return h + measureList(font, right, width);
      }
      int colW = (width - GAP) / 2;
      return Math.max(measureList(font, left, colW), measureList(font, right, colW));
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      if (isStacked(width)) {
        int curY = renderList(g, font, left, x, y, width, mouseX, mouseY);
        if (!left.isEmpty() && !right.isEmpty()) {
          curY += GAP;
        }
        renderList(g, font, right, x, curY, width, mouseX, mouseY);
        return;
      }
      int colW = (width - GAP) / 2;
      renderList(g, font, left, x, y, colW, mouseX, mouseY);
      renderList(g, font, right, x + colW + GAP, y, width - colW - GAP, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (isStacked(width)) {
        if (clickList(font, left, x, y, width, mouseX, mouseY, button)) {
          return true;
        }
        int curY = y + measureList(font, left, width) + (left.isEmpty() ? 0 : GAP);
        return clickList(font, right, x, curY, width, mouseX, mouseY, button);
      }
      int colW = (width - GAP) / 2;
      if (clickList(font, left, x, y, colW, mouseX, mouseY, button)) {
        return true;
      }
      return clickList(font, right, x + colW + GAP, y, width - colW - GAP, mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (isStacked(width)) {
        if (dragList(font, left, x, y, width, mouseX, mouseY, button)) {
          return true;
        }
        int curY = y + measureList(font, left, width) + (left.isEmpty() ? 0 : GAP);
        return dragList(font, right, x, curY, width, mouseX, mouseY, button);
      }
      int colW = (width - GAP) / 2;
      if (dragList(font, left, x, y, colW, mouseX, mouseY, button)) {
        return true;
      }
      return dragList(font, right, x + colW + GAP, y, width - colW - GAP, mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased() {
      for (SettingsSection s : left) s.mouseReleased();
      for (SettingsSection s : right) s.mouseReleased();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
      for (SettingsSection s : left) if (s.keyPressed(event)) return true;
      for (SettingsSection s : right) if (s.keyPressed(event)) return true;
      return false;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
      for (SettingsSection s : left) if (s.charTyped(event)) return true;
      for (SettingsSection s : right) if (s.charTyped(event)) return true;
      return false;
    }

    @Override
    public void clearFocus() {
      for (SettingsSection s : left) s.clearFocus();
      for (SettingsSection s : right) s.clearFocus();
    }

    private static int measureList(Font font, List<SettingsSection> list, int width) {
      int total = 0;
      for (int i = 0; i < list.size(); i++) {
        if (i > 0) total += 8;
        total += list.get(i).measureHeight(font, width);
      }
      return total;
    }

    private static int renderList(
        GuiGraphicsExtractor g,
        Font font,
        List<SettingsSection> list,
        int x,
        int y,
        int width,
        int mouseX,
        int mouseY) {
      int curY = y;
      for (int i = 0; i < list.size(); i++) {
        if (i > 0) curY += 8;
        SettingsSection s = list.get(i);
        s.render(g, font, x, curY, width, mouseX, mouseY);
        curY += s.measureHeight(font, width);
      }
      return curY;
    }

    private static boolean clickList(
        Font font,
        List<SettingsSection> list,
        int x,
        int y,
        int width,
        double mouseX,
        double mouseY,
        int button) {
      int curY = y;
      for (int i = 0; i < list.size(); i++) {
        if (i > 0) curY += 8;
        SettingsSection s = list.get(i);
        if (s.mouseClicked(font, x, curY, width, mouseX, mouseY, button)) {
          return true;
        }
        curY += s.measureHeight(font, width);
      }
      return false;
    }

    private static boolean dragList(
        Font font,
        List<SettingsSection> list,
        int x,
        int y,
        int width,
        double mouseX,
        double mouseY,
        int button) {
      int curY = y;
      for (int i = 0; i < list.size(); i++) {
        if (i > 0) curY += 8;
        SettingsSection s = list.get(i);
        if (s.mouseDragged(font, x, curY, width, mouseX, mouseY, button)) {
          return true;
        }
        curY += s.measureHeight(font, width);
      }
      return false;
    }
  }

  // ---- Toggle row ----

  public static final class ToggleRow implements SettingsSection {
    private static final int PILL_W = 58;
    private static final int PILL_H = 18;

    private final String title;
    private final String description;
    private final BooleanSupplier getter;
    private final Consumer<Boolean> setter;
    private final String onLabel;
    private final String offLabel;

    public ToggleRow(
        String title, String description, BooleanSupplier getter, Consumer<Boolean> setter) {
      this(title, description, getter, setter, "ON", "OFF");
    }

    public ToggleRow(
        String title,
        String description,
        BooleanSupplier getter,
        Consumer<Boolean> setter,
        String onLabel,
        String offLabel) {
      this.title = title;
      this.description = description;
      this.getter = getter;
      this.setter = setter;
      this.onLabel = onLabel;
      this.offLabel = offLabel;
    }

    @Override
    public int measureHeight(Font font, int width) {
      int textW = Math.max(40, width - PILL_W - 12);
      int textH = LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        textH += 2 + wrappedHeight(font, description, textW);
      }
      return Math.max(PILL_H, textH);
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      int h = measureHeight(font, width);
      int textW = Math.max(40, width - PILL_W - 12);
      g.text(font, title, x, y + 1, SettingsTheme.TEXT_PRIMARY, false);
      if (description != null && !description.isEmpty()) {
        drawWrapped(
            g, font, description, x, y + LINE_HEIGHT + 2, textW, SettingsTheme.TEXT_SECONDARY);
      }
      int pillX = x + width - PILL_W;
      int pillY = y + Math.max(0, (h - PILL_H) / 2);
      boolean hovered = SettingsTheme.hit(pillX, pillY, PILL_W, PILL_H, mouseX, mouseY);
      SettingsTheme.drawTogglePill(
          g, font, pillX, pillY, PILL_W, PILL_H, getter.getAsBoolean(), onLabel, offLabel, hovered);
    }

    @Override
    public boolean mouseClicked(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
        return false;
      }
      int h = measureHeight(font, width);
      int pillX = x + width - PILL_W;
      int pillY = y + Math.max(0, (h - PILL_H) / 2);
      if (SettingsTheme.hit(pillX, pillY, PILL_W, PILL_H, mouseX, mouseY)) {
        setter.accept(!getter.getAsBoolean());
        ModConfig.save();
        return true;
      }
      return false;
    }
  }

  // ---- Segmented option chips ----

  public record Option<T>(T value, String label) {}

  public static final class SegmentedRow<T> implements SettingsSection {
    private static final int CHIP_H = 18;
    private static final int CHIP_PAD_X = 8;
    private static final int CHIP_GAP = 5;

    private final String title;
    private final String description;
    private final List<Option<T>> options;
    private final Supplier<T> getter;
    private final Consumer<T> setter;

    public SegmentedRow(
        String title,
        String description,
        List<Option<T>> options,
        Supplier<T> getter,
        Consumer<T> setter) {
      this.title = title;
      this.description = description;
      this.options = options;
      this.getter = getter;
      this.setter = setter;
    }

    @Override
    public int measureHeight(Font font, int width) {
      int h = LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        h += 2 + wrappedHeight(font, description, width);
      }
      h += 5;
      h += measureChipRows(font, width);
      return h;
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      int curY = y;
      g.text(font, title, x, curY, SettingsTheme.TEXT_PRIMARY, false);
      curY += LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        curY = drawWrapped(g, font, description, x, curY + 2, width, SettingsTheme.TEXT_SECONDARY);
      }
      curY += 5;

      T current = getter.get();
      int curX = x;
      for (Option<T> opt : options) {
        int cw = chipWidth(font, opt.label());
        if (curX > x && curX + cw > x + width) {
          curX = x;
          curY += CHIP_H + CHIP_GAP;
        }
        boolean selected = opt.value().equals(current);
        boolean hovered = SettingsTheme.hit(curX, curY, cw, CHIP_H, mouseX, mouseY);
        SettingsTheme.drawChip(g, font, curX, curY, cw, CHIP_H, opt.label(), selected, hovered);
        curX += cw + CHIP_GAP;
      }
    }

    @Override
    public boolean mouseClicked(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
        return false;
      }
      int curY = y + LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        curY += 2 + wrappedHeight(font, description, width);
      }
      curY += 5;

      int curX = x;
      for (Option<T> opt : options) {
        int cw = chipWidth(font, opt.label());
        if (curX > x && curX + cw > x + width) {
          curX = x;
          curY += CHIP_H + CHIP_GAP;
        }
        if (SettingsTheme.hit(curX, curY, cw, CHIP_H, mouseX, mouseY)) {
          setter.accept(opt.value());
          ModConfig.save();
          return true;
        }
        curX += cw + CHIP_GAP;
      }
      return false;
    }

    private int measureChipRows(Font font, int width) {
      int rows = 1;
      int curX = 0;
      for (Option<T> opt : options) {
        int cw = chipWidth(font, opt.label());
        if (curX > 0 && curX + cw > width) {
          rows++;
          curX = 0;
        }
        curX += cw + CHIP_GAP;
      }
      return rows * CHIP_H + (rows - 1) * CHIP_GAP;
    }

    private static int chipWidth(Font font, String label) {
      return font.width(label) + CHIP_PAD_X * 2;
    }
  }

  // ---- Draggable slider row with precision step buttons ----

  public static final class SliderRow implements SettingsSection {
    private static final int TRACK_H = 16;
    private static final int STEP_BTN_W = 18;

    private final String title;
    private final String description;
    private final double min;
    private final double max;
    private final double step;
    private final DoubleSupplier getter;
    private final DoubleConsumer setter;
    private final DoubleFunction<String> formatter;
    private boolean dragging = false;

    public SliderRow(
        String title,
        String description,
        double min,
        double max,
        double step,
        DoubleSupplier getter,
        DoubleConsumer setter,
        DoubleFunction<String> formatter) {
      this.title = title;
      this.description = description;
      this.min = min;
      this.max = max;
      this.step = step;
      this.getter = getter;
      this.setter = setter;
      this.formatter = formatter;
    }

    @Override
    public int measureHeight(Font font, int width) {
      int h = LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        h += 2 + wrappedHeight(font, description, width);
      }
      return h + 5 + TRACK_H;
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      double value = clampStep(getter.getAsDouble());
      String badge = formatter.apply(value);
      int badgeW = font.width(badge) + 10;

      g.text(font, title, x, y + 1, SettingsTheme.TEXT_PRIMARY, false);
      SettingsTheme.drawRect(
          g,
          x + width - badgeW,
          y - 1,
          badgeW,
          LINE_HEIGHT + 2,
          SettingsTheme.ACCENT_SOFT,
          SettingsTheme.ACCENT_BORDER);
      g.text(font, badge, x + width - badgeW + 5, y + 1, SettingsTheme.TEXT_ON_ACCENT, false);

      int curY = y + LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        curY = drawWrapped(g, font, description, x, curY + 2, width, SettingsTheme.TEXT_SECONDARY);
      }
      curY += 5;

      int decX = x;
      int incX = x + width - STEP_BTN_W;
      int trackX = x + STEP_BTN_W + 6;
      int trackW = Math.max(20, width - (STEP_BTN_W + 6) * 2);

      SettingsTheme.drawChip(
          g,
          font,
          decX,
          curY,
          STEP_BTN_W,
          TRACK_H,
          "-",
          false,
          SettingsTheme.hit(decX, curY, STEP_BTN_W, TRACK_H, mouseX, mouseY));
      SettingsTheme.drawChip(
          g,
          font,
          incX,
          curY,
          STEP_BTN_W,
          TRACK_H,
          "+",
          false,
          SettingsTheme.hit(incX, curY, STEP_BTN_W, TRACK_H, mouseX, mouseY));

      int barY = curY + (TRACK_H - 4) / 2;
      g.fill(trackX, barY, trackX + trackW, barY + 4, SettingsTheme.SLIDER_TRACK);
      double fraction = max > min ? (value - min) / (max - min) : 0.0;
      int fillW = (int) Math.round(trackW * fraction);
      g.fill(trackX, barY, trackX + fillW, barY + 4, SettingsTheme.SLIDER_FILL);

      int thumbX = trackX + Math.max(0, Math.min(trackW - 6, fillW - 3));
      SettingsTheme.drawRect(
          g,
          thumbX,
          curY + 2,
          6,
          TRACK_H - 4,
          SettingsTheme.SLIDER_THUMB,
          SettingsTheme.ACCENT_BORDER);
    }

    @Override
    public boolean mouseClicked(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
        return false;
      }
      int curY = trackY(font, y, width);
      int decX = x;
      int incX = x + width - STEP_BTN_W;
      int trackX = x + STEP_BTN_W + 6;
      int trackW = Math.max(20, width - (STEP_BTN_W + 6) * 2);

      if (SettingsTheme.hit(decX, curY, STEP_BTN_W, TRACK_H, mouseX, mouseY)) {
        applyValue(getter.getAsDouble() - step);
        return true;
      }
      if (SettingsTheme.hit(incX, curY, STEP_BTN_W, TRACK_H, mouseX, mouseY)) {
        applyValue(getter.getAsDouble() + step);
        return true;
      }
      if (SettingsTheme.hit(trackX - 3, curY, trackW + 6, TRACK_H, mouseX, mouseY)) {
        dragging = true;
        updateFromMouse(trackX, trackW, mouseX);
        return true;
      }
      return false;
    }

    @Override
    public boolean mouseDragged(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (!dragging) {
        return false;
      }
      int trackX = x + STEP_BTN_W + 6;
      int trackW = Math.max(20, width - (STEP_BTN_W + 6) * 2);
      updateFromMouse(trackX, trackW, mouseX);
      return true;
    }

    @Override
    public void mouseReleased() {
      dragging = false;
    }

    private int trackY(Font font, int y, int width) {
      int curY = y + LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        curY += 2 + wrappedHeight(font, description, width);
      }
      return curY + 5;
    }

    private void updateFromMouse(int trackX, int trackW, double mouseX) {
      double fraction = Math.clamp((mouseX - trackX) / trackW, 0.0, 1.0);
      applyValue(min + fraction * (max - min));
    }

    private void applyValue(double raw) {
      double clamped = clampStep(raw);
      setter.accept(clamped);
      ModConfig.save();
    }

    private double clampStep(double raw) {
      double clamped = Math.max(min, Math.min(max, raw));
      if (step > 0.0) {
        double steps = Math.round((clamped - min) / step);
        clamped = Math.max(min, Math.min(max, min + steps * step));
      }
      return clamped;
    }
  }

  // ---- Color row: preset swatches + inline #RRGGBB hex editor + Reset ----

  public static final class ColorRow implements SettingsSection {
    private static final int SWATCH_SIZE = 14;
    private static final int SWATCH_GAP = 4;
    private static final int INPUT_W = 62;
    private static final int RESET_W = 42;
    private static final int ROW_H = 18;

    private final String title;
    private final String description;
    private final int defaultColor;
    private final IntSupplier getter;
    private final IntConsumer setter;

    private String inputText;
    private boolean focused = false;
    private boolean invalid = false;

    public ColorRow(
        String title,
        String description,
        int defaultColor,
        IntSupplier getter,
        IntConsumer setter) {
      this.title = title;
      this.description = description;
      this.defaultColor = defaultColor;
      this.getter = getter;
      this.setter = setter;
      this.inputText = SettingsTheme.formatHexRgb(getter.getAsInt());
    }

    @Override
    public int measureHeight(Font font, int width) {
      int h = LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        h += 2 + wrappedHeight(font, description, width);
      }
      return h + 5 + ROW_H;
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      int current = getter.getAsInt();
      if (!focused) {
        inputText = SettingsTheme.formatHexRgb(current);
        invalid = false;
      }

      g.text(font, title, x, y + 1, SettingsTheme.TEXT_PRIMARY, false);
      int curY = y + LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        curY = drawWrapped(g, font, description, x, curY + 2, width, SettingsTheme.TEXT_SECONDARY);
      }
      curY += 5;

      // Active preview swatch
      SettingsTheme.drawRect(
          g, x, curY + 1, 16, ROW_H - 2, 0xFF000000 | (current & 0x00FFFFFF), 0xFFFFFFFF);

      int resetX = x + width - RESET_W;
      int inputX = resetX - 6 - INPUT_W;
      int swatchX = x + 22;
      int maxSwatchX = inputX - 6;

      for (int preset : SettingsTheme.COLOR_PRESETS) {
        if (swatchX + SWATCH_SIZE > maxSwatchX) {
          break;
        }
        int argb = 0xFF000000 | preset;
        boolean selected = (current & 0x00FFFFFF) == preset;
        boolean hovered =
            SettingsTheme.hit(swatchX, curY + 2, SWATCH_SIZE, SWATCH_SIZE, mouseX, mouseY);
        int border = selected ? 0xFFFFFFFF : (hovered ? 0xFFCBD5E1 : 0xFF334155);
        SettingsTheme.drawRect(g, swatchX, curY + 2, SWATCH_SIZE, SWATCH_SIZE, argb, border);
        swatchX += SWATCH_SIZE + SWATCH_GAP;
      }

      // Hex input box
      int inputBorder =
          invalid
              ? SettingsTheme.INPUT_BORDER_ERROR
              : (focused ? SettingsTheme.INPUT_BORDER_FOCUSED : SettingsTheme.INPUT_BORDER);
      SettingsTheme.drawRect(g, inputX, curY, INPUT_W, ROW_H, SettingsTheme.INPUT_BG, inputBorder);
      String shown =
          inputText + (focused && ((System.currentTimeMillis() / 500) % 2 == 0) ? "_" : "");
      g.text(font, shown, inputX + 5, curY + 5, SettingsTheme.TEXT_PRIMARY, false);

      // Reset chip
      boolean resetHovered = SettingsTheme.hit(resetX, curY, RESET_W, ROW_H, mouseX, mouseY);
      SettingsTheme.drawChip(g, font, resetX, curY, RESET_W, ROW_H, "Reset", false, resetHovered);
    }

    @Override
    public boolean mouseClicked(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
        return false;
      }
      int curY = y + LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        curY += 2 + wrappedHeight(font, description, width);
      }
      curY += 5;

      int resetX = x + width - RESET_W;
      int inputX = resetX - 6 - INPUT_W;
      int swatchX = x + 22;
      int maxSwatchX = inputX - 6;

      for (int preset : SettingsTheme.COLOR_PRESETS) {
        if (swatchX + SWATCH_SIZE > maxSwatchX) {
          break;
        }
        if (SettingsTheme.hit(swatchX, curY + 2, SWATCH_SIZE, SWATCH_SIZE, mouseX, mouseY)) {
          focused = false;
          invalid = false;
          setter.accept(0xFF000000 | preset);
          inputText = SettingsTheme.formatHexRgb(preset);
          ModConfig.save();
          return true;
        }
        swatchX += SWATCH_SIZE + SWATCH_GAP;
      }

      if (SettingsTheme.hit(inputX, curY, INPUT_W, ROW_H, mouseX, mouseY)) {
        focused = true;
        return true;
      }
      if (SettingsTheme.hit(resetX, curY, RESET_W, ROW_H, mouseX, mouseY)) {
        focused = false;
        invalid = false;
        setter.accept(defaultColor);
        inputText = SettingsTheme.formatHexRgb(defaultColor);
        ModConfig.save();
        return true;
      }
      focused = false;
      return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
      if (!focused) {
        return false;
      }
      int key = event.key();
      if (key == InputConstants.KEY_ESCAPE || key == InputConstants.KEY_RETURN) {
        focused = false;
        return true;
      }
      if (key == InputConstants.KEY_BACKSPACE) {
        if (!inputText.isEmpty()) {
          inputText = inputText.substring(0, inputText.length() - 1);
          tryCommitHex();
        }
        return true;
      }
      if (key == InputConstants.KEY_V && (event.modifiers() & MOD_CTRL_OR_CMD) != 0) {
        String clip = Minecraft.getInstance().keyboardHandler.getClipboard();
        if (clip != null) {
          String filtered = filterHex(clip);
          inputText = filtered.length() > 7 ? filtered.substring(0, 7) : filtered;
          tryCommitHex();
        }
        return true;
      }
      return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
      if (!focused) {
        return false;
      }
      int cp = event.codepoint();
      if ((cp == '#' && inputText.isEmpty())
          || (cp >= '0' && cp <= '9')
          || (cp >= 'a' && cp <= 'f')
          || (cp >= 'A' && cp <= 'F')) {
        if (inputText.length() < 7) {
          inputText += Character.toUpperCase((char) cp);
          tryCommitHex();
        }
      }
      return true;
    }

    @Override
    public void clearFocus() {
      focused = false;
    }

    private void tryCommitHex() {
      Integer parsed = SettingsTheme.parseHexRgb(inputText);
      if (parsed != null) {
        invalid = false;
        setter.accept(parsed);
        ModConfig.save();
      } else {
        invalid = true;
      }
    }

    private static String filterHex(String raw) {
      StringBuilder sb = new StringBuilder();
      for (int i = 0; i < raw.length(); i++) {
        char c = raw.charAt(i);
        if ((c == '#' && sb.isEmpty())
            || (c >= '0' && c <= '9')
            || (c >= 'a' && c <= 'f')
            || (c >= 'A' && c <= 'F')) {
          sb.append(Character.toUpperCase(c));
        }
      }
      return sb.toString();
    }
  }

  // ---- Action button row ----

  public static final class ActionRow implements SettingsSection {
    private static final int BTN_H = 18;

    private final String title;
    private final String description;
    private final Supplier<String> buttonLabel;
    private final Runnable onClick;

    public ActionRow(
        String title, String description, Supplier<String> buttonLabel, Runnable onClick) {
      this.title = title;
      this.description = description;
      this.buttonLabel = buttonLabel;
      this.onClick = onClick;
    }

    @Override
    public int measureHeight(Font font, int width) {
      int btnW = buttonWidth(font);
      int textW = Math.max(40, width - btnW - 12);
      int textH = LINE_HEIGHT;
      if (description != null && !description.isEmpty()) {
        textH += 2 + wrappedHeight(font, description, textW);
      }
      return Math.max(BTN_H, textH);
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      int h = measureHeight(font, width);
      int btnW = buttonWidth(font);
      int textW = Math.max(40, width - btnW - 12);

      g.text(font, title, x, y + 1, SettingsTheme.TEXT_PRIMARY, false);
      if (description != null && !description.isEmpty()) {
        drawWrapped(
            g, font, description, x, y + LINE_HEIGHT + 2, textW, SettingsTheme.TEXT_SECONDARY);
      }

      int btnX = x + width - btnW;
      int btnY = y + Math.max(0, (h - BTN_H) / 2);
      boolean hovered = SettingsTheme.hit(btnX, btnY, btnW, BTN_H, mouseX, mouseY);
      SettingsTheme.drawActionButton(
          g, font, btnX, btnY, btnW, BTN_H, buttonLabel.get(), false, false, hovered);
    }

    @Override
    public boolean mouseClicked(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
        return false;
      }
      int h = measureHeight(font, width);
      int btnW = buttonWidth(font);
      int btnX = x + width - btnW;
      int btnY = y + Math.max(0, (h - BTN_H) / 2);
      if (SettingsTheme.hit(btnX, btnY, btnW, BTN_H, mouseX, mouseY)) {
        onClick.run();
        return true;
      }
      return false;
    }

    private int buttonWidth(Font font) {
      return Math.max(70, font.width(buttonLabel.get()) + 16);
    }
  }

  // ---- Image strip (1 or 2 crisp screenshots) ----

  public record ImageItem(Identifier texture, int naturalW, int naturalH, String caption) {}

  public static final class ImageStrip implements SettingsSection {
    private static final int IMG_GAP = 8;
    private static final int MAX_HEIGHT = 110;

    private final List<ImageItem> items;

    public ImageStrip(List<ImageItem> items) {
      this.items = items;
    }

    @Override
    public int measureHeight(Font font, int width) {
      int maxH = 0;
      int slotW = items.size() <= 1 ? width : (width - IMG_GAP * (items.size() - 1)) / items.size();
      for (ImageItem item : items) {
        int[] dims = scaledDims(item, slotW - 4, MAX_HEIGHT);
        int h = dims[1] + 4 + (item.caption() != null ? LINE_HEIGHT + 2 : 0);
        maxH = Math.max(maxH, h);
      }
      return maxH;
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      int slotW = items.size() <= 1 ? width : (width - IMG_GAP * (items.size() - 1)) / items.size();
      int curX = x;
      for (ImageItem item : items) {
        int[] dims = scaledDims(item, slotW - 4, MAX_HEIGHT);
        int drawW = dims[0];
        int drawH = dims[1];
        SettingsTheme.drawRect(
            g, curX, y, drawW + 4, drawH + 4, SettingsTheme.SUBPANEL_BG, SettingsTheme.CARD_BORDER);
        g.blit(item.texture(), curX + 2, y + 2, curX + 2 + drawW, y + 2 + drawH, 0f, 1f, 0f, 1f);
        if (item.caption() != null) {
          g.text(font, item.caption(), curX + 2, y + drawH + 6, SettingsTheme.TEXT_MUTED, false);
        }
        curX += slotW + IMG_GAP;
      }
    }

    private static int[] scaledDims(ImageItem item, int maxW, int maxH) {
      double scale = 1.0;
      if (item.naturalW() > maxW && maxW > 0) {
        scale = Math.min(scale, (double) maxW / item.naturalW());
      }
      if (item.naturalH() > maxH && maxH > 0) {
        scale = Math.min(scale, (double) maxH / item.naturalH());
      }
      return new int[] {
        Math.max(1, (int) Math.round(item.naturalW() * scale)),
        Math.max(1, (int) Math.round(item.naturalH() * scale))
      };
    }
  }

  // ---- Wrapped text note ----

  public static final class TextNoteSection implements SettingsSection {
    private final String text;
    private final int color;

    public TextNoteSection(String text, int color) {
      this.text = text;
      this.color = color;
    }

    @Override
    public int measureHeight(Font font, int width) {
      return wrappedHeight(font, text, width);
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      drawWrapped(g, font, text, x, y, width, color);
    }
  }

  // ---- Curated sound picker + custom soundId input + preview ----

  public record SoundOption(String displayName, String soundId) {}

  public static final class SoundPickerSection implements SettingsSection {
    private static final int CHIP_H = 18;
    private static final int CHIP_GAP = 5;
    private static final int INPUT_H = 18;
    private static final int PLAY_W = 54;

    private final List<SoundOption> options;
    private final Supplier<String> getter;
    private final Consumer<String> setter;
    private final Consumer<String> previewer;

    private String customInput;
    private boolean focused = false;

    public SoundPickerSection(
        List<SoundOption> options,
        Supplier<String> getter,
        Consumer<String> setter,
        Consumer<String> previewer) {
      this.options = options;
      this.getter = getter;
      this.setter = setter;
      this.previewer = previewer;
      this.customInput = getter.get() == null ? "" : getter.get();
    }

    @Override
    public int measureHeight(Font font, int width) {
      int h = LINE_HEIGHT + 4; // label
      h += measureChipRows(font, width);
      h += 8 + LINE_HEIGHT + 3 + INPUT_H; // custom soundId row
      return h;
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      String current = getter.get() == null ? "" : getter.get();
      if (!focused) {
        customInput = current;
      }

      g.text(
          font, "Alert Sound (click to select & preview)", x, y, SettingsTheme.TEXT_PRIMARY, false);
      int curY = y + LINE_HEIGHT + 4;

      int curX = x;
      for (SoundOption opt : options) {
        String label = "♪ " + opt.displayName();
        int cw = font.width(label) + 14;
        if (curX > x && curX + cw > x + width) {
          curX = x;
          curY += CHIP_H + CHIP_GAP;
        }
        boolean selected = opt.soundId().equals(current);
        boolean hovered = SettingsTheme.hit(curX, curY, cw, CHIP_H, mouseX, mouseY);
        SettingsTheme.drawChip(g, font, curX, curY, cw, CHIP_H, label, selected, hovered);
        curX += cw + CHIP_GAP;
      }

      curY += CHIP_H + 8;
      g.text(font, "Custom Minecraft Sound ID", x, curY, SettingsTheme.TEXT_SECONDARY, false);
      curY += LINE_HEIGHT + 3;

      int inputW = Math.max(60, width - PLAY_W - 6);
      int border = focused ? SettingsTheme.INPUT_BORDER_FOCUSED : SettingsTheme.INPUT_BORDER;
      SettingsTheme.drawRect(g, x, curY, inputW, INPUT_H, SettingsTheme.INPUT_BG, border);
      String caret = focused && ((System.currentTimeMillis() / 500) % 2 == 0) ? "_" : "";
      String display = font.plainSubstrByWidth(customInput + caret, inputW - 10, true);
      g.text(font, display, x + 5, curY + 5, SettingsTheme.TEXT_PRIMARY, false);

      int playX = x + inputW + 6;
      boolean playHovered = SettingsTheme.hit(playX, curY, PLAY_W, INPUT_H, mouseX, mouseY);
      SettingsTheme.drawActionButton(
          g, font, playX, curY, PLAY_W, INPUT_H, "♪ Play", false, false, playHovered);
    }

    @Override
    public boolean mouseClicked(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
        return false;
      }
      int curY = y + LINE_HEIGHT + 4;
      int curX = x;
      for (SoundOption opt : options) {
        String label = "♪ " + opt.displayName();
        int cw = font.width(label) + 14;
        if (curX > x && curX + cw > x + width) {
          curX = x;
          curY += CHIP_H + CHIP_GAP;
        }
        if (SettingsTheme.hit(curX, curY, cw, CHIP_H, mouseX, mouseY)) {
          focused = false;
          setter.accept(opt.soundId());
          customInput = opt.soundId();
          ModConfig.save();
          previewer.accept(opt.soundId());
          return true;
        }
        curX += cw + CHIP_GAP;
      }

      curY += CHIP_H + 8 + LINE_HEIGHT + 3;
      int inputW = Math.max(60, width - PLAY_W - 6);
      if (SettingsTheme.hit(x, curY, inputW, INPUT_H, mouseX, mouseY)) {
        focused = true;
        return true;
      }
      int playX = x + inputW + 6;
      if (SettingsTheme.hit(playX, curY, PLAY_W, INPUT_H, mouseX, mouseY)) {
        String trimmed = customInput.trim();
        if (!trimmed.isEmpty()) {
          setter.accept(trimmed);
          ModConfig.save();
          previewer.accept(trimmed);
        }
        return true;
      }
      focused = false;
      return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
      if (!focused) {
        return false;
      }
      int key = event.key();
      if (key == InputConstants.KEY_ESCAPE || key == InputConstants.KEY_RETURN) {
        commitCustom();
        focused = false;
        return true;
      }
      if (key == InputConstants.KEY_BACKSPACE) {
        if (!customInput.isEmpty()) {
          customInput = customInput.substring(0, customInput.length() - 1);
          commitCustom();
        }
        return true;
      }
      if (key == InputConstants.KEY_V && (event.modifiers() & MOD_CTRL_OR_CMD) != 0) {
        String clip = Minecraft.getInstance().keyboardHandler.getClipboard();
        if (clip != null) {
          for (int i = 0; i < clip.length() && customInput.length() < 96; i++) {
            char c = clip.charAt(i);
            if (isSoundIdChar(c)) {
              customInput += Character.toLowerCase(c);
            }
          }
          commitCustom();
        }
        return true;
      }
      return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
      if (!focused) {
        return false;
      }
      char c = (char) event.codepoint();
      if (isSoundIdChar(c) && customInput.length() < 96) {
        customInput += Character.toLowerCase(c);
        commitCustom();
      }
      return true;
    }

    @Override
    public void clearFocus() {
      if (focused) {
        commitCustom();
      }
      focused = false;
    }

    private void commitCustom() {
      String trimmed = customInput.trim();
      if (!trimmed.isEmpty()) {
        setter.accept(trimmed);
        ModConfig.save();
      }
    }

    private static boolean isSoundIdChar(char c) {
      return (c >= 'a' && c <= 'z')
          || (c >= 'A' && c <= 'Z')
          || (c >= '0' && c <= '9')
          || c == '.'
          || c == '_'
          || c == '-'
          || c == ':'
          || c == '/';
    }

    private int measureChipRows(Font font, int width) {
      int rows = 1;
      int curX = 0;
      for (SoundOption opt : options) {
        int cw = font.width("♪ " + opt.displayName()) + 14;
        if (curX > 0 && curX + cw > width) {
          rows++;
          curX = 0;
        }
        curX += cw + CHIP_GAP;
      }
      return rows * CHIP_H + (rows - 1) * CHIP_GAP;
    }
  }

  // ---- Overall 1K / 5K / 10K progress summary bars ----

  public static final class ProgressSummarySection implements SettingsSection {
    private static final int BAR_H = 12;
    private static final int GAP = 8;

    private record ProgressData(double percentage, long remainingSeconds) {}

    @Override
    public int measureHeight(Font font, int width) {
      return LINE_HEIGHT + 4 + BAR_H;
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      int barW = Math.max(40, (width - GAP * 2) / 3);
      renderBar(g, font, x, y, barW, "1K", 1000);
      renderBar(g, font, x + barW + GAP, y, barW, "5K", 5000);
      renderBar(g, font, x + (barW + GAP) * 2, y, width - (barW + GAP) * 2, "10K", 10000);
    }

    private static void renderBar(
        GuiGraphicsExtractor g, Font font, int x, int y, int w, String label, int goal) {
      ProgressData data = calculateProgress(goal);
      String left = String.format(Locale.ROOT, "%s: %.1f%%", label, data.percentage());
      String right =
          data.remainingSeconds() > 0
              ? TimeFormatUtil.formatDuration(data.remainingSeconds())
              : "Done";

      g.text(font, left, x, y, SettingsTheme.TEXT_PRIMARY, false);
      int rw = font.width(right);
      if (x + font.width(left) + 4 < x + w - rw) {
        g.text(font, right, x + w - rw, y, SettingsTheme.TEXT_MUTED, false);
      }

      int barY = y + LINE_HEIGHT + 3;
      SettingsTheme.drawRect(
          g, x, barY, w, BAR_H, SettingsTheme.SLIDER_TRACK, SettingsTheme.CARD_BORDER);
      int fillW = (int) Math.round((w - 2) * Math.clamp(data.percentage() / 100.0, 0.0, 1.0));
      if (fillW > 0) {
        int color = data.percentage() >= 100.0 ? 0xFF22C55E : SettingsTheme.ACCENT;
        g.fill(x + 1, barY + 1, x + 1 + fillW, barY + BAR_H - 1, color);
      }
    }

    private static ProgressData calculateProgress(int goal) {
      RideCountManager countManager = RideCountManager.getInstance();
      long totalSecondsNeeded = 0;
      long totalSecondsFromZero = 0;
      long completedSeconds = 0;

      LocalDate today = LocalDate.now();
      ServerRideAvailability availability = ServerRideAvailability.getInstance();
      for (RideName ride : RideName.sortedByDisplayName()) {
        if (ModConfig.currentSetting.hiddenRides.contains(ride.toMatchString())) {
          continue;
        }
        if (ride.isSeasonal() && !SeasonalRideSchedule.isAvailable(ride, today, availability)) {
          continue;
        }
        if (!ride.hasKnownRideTime()) {
          continue;
        }
        int rideTimeSeconds = ride.getRideTime();
        int currentCount = countManager.getRideCount(ride);
        totalSecondsFromZero += (long) goal * rideTimeSeconds;
        if (currentCount >= goal) {
          completedSeconds += (long) goal * rideTimeSeconds;
        } else {
          completedSeconds += (long) currentCount * rideTimeSeconds;
          totalSecondsNeeded += (long) (goal - currentCount) * rideTimeSeconds;
        }
      }
      double pct =
          totalSecondsFromZero > 0
              ? ((double) completedSeconds / totalSecondsFromZero) * 100.0
              : 0.0;
      return new ProgressData(pct, totalSecondsNeeded);
    }
  }

  // ---- Live Strategy Hub preview ----

  public static final class StrategyPreviewSection implements SettingsSection {
    private static final int PREVIEW_ROWS = 6;

    @Override
    public int measureHeight(Font font, int width) {
      List<RideGoal> goals = StrategyCalculator.getTopGoals(PREVIEW_ROWS);
      int rows = goals.isEmpty() ? 1 : (goals.size() + 1) / 2;
      return LINE_HEIGHT + 4 + 8 + rows * LINE_HEIGHT;
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      g.text(font, "Live Strategy Hub Preview", x, y, SettingsTheme.TEXT_GOLD, false);
      int boxY = y + LINE_HEIGHT + 4;
      List<RideGoal> goals = StrategyCalculator.getTopGoals(PREVIEW_ROWS);
      int rows = goals.isEmpty() ? 1 : (goals.size() + 1) / 2;
      int boxH = 8 + rows * LINE_HEIGHT;

      int alpha = (int) Math.round(ModConfig.currentSetting.hudBackgroundOpacity * 2.55);
      SettingsTheme.drawRect(g, x, boxY, width, boxH, (alpha << 24), SettingsTheme.CARD_BORDER);

      if (goals.isEmpty()) {
        g.text(
            font,
            "No active ride goals match your current filters.",
            x + 6,
            boxY + 4,
            SettingsTheme.TEXT_MUTED,
            false);
        return;
      }

      boolean shortNames = ModConfig.currentSetting.displayShortName;
      SortingRules rules = ModConfig.currentSetting.sortingRules;
      int normalColor = ModConfig.currentSetting.trackerNormalColor;
      int leftCount = (goals.size() + 1) / 2;
      int colW = (width - 16) / 2;

      for (int i = 0; i < goals.size(); i++) {
        RideGoal goal = goals.get(i);
        boolean rightCol = i >= leftCount;
        int row = rightCol ? i - leftCount : i;
        String name = shortNames ? goal.getRide().getShortName() : goal.getRide().getDisplayName();
        int ridesNeeded =
            (rules == SortingRules.TOTAL_TIME_ASC || rules == SortingRules.TOTAL_TIME_DESC)
                ? goal.getMaxRidesNeeded()
                : goal.getNextGoalRidesNeeded();
        long timeNeeded =
            (rules == SortingRules.TOTAL_TIME_ASC || rules == SortingRules.TOTAL_TIME_DESC)
                ? goal.getMaxTimeNeeded()
                : goal.getNextGoalTimeNeeded();
        String line =
            String.format(
                "%s - %d more, %s",
                name, ridesNeeded, StrategyHudBase.formatStrategyDuration(timeNeeded));
        line = font.plainSubstrByWidth(line, Math.max(30, colW));
        int drawX = rightCol ? x + width - 6 - font.width(line) : x + 6;
        g.text(font, line, drawX, boxY + 4 + row * LINE_HEIGHT, normalColor, false);
      }
    }
  }

  // ---- Multi-column park-grouped ride visibility checklist ----

  public static final class RideChecklistSection implements SettingsSection {
    private static final int ROW_H = 16;
    private static final int ROW_GAP = 3;
    private static final int COL_GAP = 8;
    private static final int HEADER_BTN_H = 15;

    private final String parkTitle;
    private final List<RideName> rides;

    public RideChecklistSection(String parkTitle, List<RideName> rides) {
      this.parkTitle = parkTitle;
      this.rides = rides;
    }

    private int columnCount(int width) {
      return width >= 360 ? 2 : 1;
    }

    @Override
    public int measureHeight(Font font, int width) {
      int cols = columnCount(width);
      int rows = (rides.size() + cols - 1) / cols;
      return HEADER_BTN_H + 6 + rows * (ROW_H + ROW_GAP);
    }

    @Override
    public void render(
        GuiGraphicsExtractor g, Font font, int x, int y, int width, int mouseX, int mouseY) {
      Set<String> hidden = ModConfig.currentSetting.hiddenRides;
      int visibleCount = 0;
      for (RideName r : rides) {
        if (!hidden.contains(r.toMatchString())) {
          visibleCount++;
        }
      }

      String header = parkTitle + " (" + visibleCount + "/" + rides.size() + ")";
      g.text(
          font,
          Component.literal(header).withStyle(s -> s.withBold(true)),
          x,
          y + 3,
          SettingsTheme.TEXT_GOLD,
          false);

      int hideAllW = 46;
      int showAllW = 50;
      int hideAllX = x + width - hideAllW;
      int showAllX = hideAllX - 4 - showAllW;
      SettingsTheme.drawChip(
          g,
          font,
          showAllX,
          y,
          showAllW,
          HEADER_BTN_H,
          "Show all",
          false,
          SettingsTheme.hit(showAllX, y, showAllW, HEADER_BTN_H, mouseX, mouseY));
      SettingsTheme.drawChip(
          g,
          font,
          hideAllX,
          y,
          hideAllW,
          HEADER_BTN_H,
          "Hide all",
          false,
          SettingsTheme.hit(hideAllX, y, hideAllW, HEADER_BTN_H, mouseX, mouseY));

      int cols = columnCount(width);
      int colW = cols == 1 ? width : (width - COL_GAP) / 2;
      int rows = (rides.size() + cols - 1) / cols;
      int listY = y + HEADER_BTN_H + 6;

      for (int i = 0; i < rides.size(); i++) {
        RideName ride = rides.get(i);
        int col = cols == 1 ? 0 : i / rows;
        int row = cols == 1 ? i : i % rows;
        int rx = x + col * (colW + COL_GAP);
        int ry = listY + row * (ROW_H + ROW_GAP);

        boolean visible = !hidden.contains(ride.toMatchString());
        boolean hovered = SettingsTheme.hit(rx, ry, colW, ROW_H, mouseX, mouseY);
        int bg = hovered ? SettingsTheme.CHIP_HOVER : SettingsTheme.SUBPANEL_BG;
        int border = visible ? SettingsTheme.TOGGLE_ON_BORDER : SettingsTheme.CARD_BORDER;
        SettingsTheme.drawRect(g, rx, ry, colW, ROW_H, bg, border);

        // Checkbox square
        int boxX = rx + 4;
        int boxY = ry + 3;
        int boxSize = 10;
        SettingsTheme.drawRect(
            g,
            boxX,
            boxY,
            boxSize,
            boxSize,
            visible ? SettingsTheme.TOGGLE_ON_BG : SettingsTheme.INPUT_BG,
            visible ? SettingsTheme.TOGGLE_ON_KNOB : SettingsTheme.CHIP_BORDER);
        if (visible) {
          g.text(font, "✓", boxX + 2, boxY + 1, SettingsTheme.TOGGLE_ON_KNOB, false);
        }

        String timeText = TimeFormatUtil.formatDuration(ride.getRideTime());
        int timeW = font.width(timeText);
        int maxNameW = Math.max(20, colW - 22 - timeW - 8);
        String name = font.plainSubstrByWidth(ride.getDisplayName(), maxNameW);
        g.text(
            font,
            name,
            rx + 18,
            ry + 4,
            visible ? SettingsTheme.TEXT_PRIMARY : SettingsTheme.TEXT_MUTED,
            false);
        g.text(font, timeText, rx + colW - timeW - 5, ry + 4, SettingsTheme.TEXT_MUTED, false);
      }
    }

    @Override
    public boolean mouseClicked(
        Font font, int x, int y, int width, double mouseX, double mouseY, int button) {
      if (button != InputConstants.MOUSE_BUTTON_LEFT) {
        return false;
      }
      Set<String> hidden = ModConfig.currentSetting.hiddenRides;
      int hideAllW = 46;
      int showAllW = 50;
      int hideAllX = x + width - hideAllW;
      int showAllX = hideAllX - 4 - showAllW;

      if (SettingsTheme.hit(showAllX, y, showAllW, HEADER_BTN_H, mouseX, mouseY)) {
        for (RideName r : rides) {
          hidden.remove(r.toMatchString());
        }
        ModConfig.save();
        return true;
      }
      if (SettingsTheme.hit(hideAllX, y, hideAllW, HEADER_BTN_H, mouseX, mouseY)) {
        for (RideName r : rides) {
          hidden.add(r.toMatchString());
        }
        ModConfig.save();
        return true;
      }

      int cols = columnCount(width);
      int colW = cols == 1 ? width : (width - COL_GAP) / 2;
      int rows = (rides.size() + cols - 1) / cols;
      int listY = y + HEADER_BTN_H + 6;

      for (int i = 0; i < rides.size(); i++) {
        RideName ride = rides.get(i);
        int col = cols == 1 ? 0 : i / rows;
        int row = cols == 1 ? i : i % rows;
        int rx = x + col * (colW + COL_GAP);
        int ry = listY + row * (ROW_H + ROW_GAP);
        if (SettingsTheme.hit(rx, ry, colW, ROW_H, mouseX, mouseY)) {
          String key = ride.toMatchString();
          if (hidden.contains(key)) {
            hidden.remove(key);
          } else {
            hidden.add(key);
          }
          ModConfig.save();
          return true;
        }
      }
      return false;
    }
  }

  // ---- Text wrapping helpers ----

  static int wrappedHeight(Font font, String text, int maxWidth) {
    List<FormattedCharSequence> lines = font.split(Component.literal(text), Math.max(20, maxWidth));
    return Math.max(1, lines.size()) * LINE_HEIGHT;
  }

  static int drawWrapped(
      GuiGraphicsExtractor g, Font font, String text, int x, int y, int maxWidth, int color) {
    List<FormattedCharSequence> lines = font.split(Component.literal(text), Math.max(20, maxWidth));
    int curY = y;
    for (FormattedCharSequence line : lines) {
      g.text(font, line, x, curY, color, false);
      curY += LINE_HEIGHT;
    }
    return curY;
  }
}
