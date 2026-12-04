package com.chenweikeng.imf.nra.config.ui;

import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shared visual palette and flat-UI drawing primitives for the unified IMF settings screen. */
public final class SettingsTheme {
  private SettingsTheme() {}

  // Surfaces
  public static final int BACKDROP = 0xD8090C12;
  public static final int SIDEBAR_BG = 0xF210141E;
  public static final int HEADER_BG = 0xEE0D1119;
  public static final int FOOTER_BG = 0xF210141E;
  public static final int CARD_BG = 0xEE161C29;
  public static final int CARD_BORDER = 0xFF283145;
  public static final int SUBPANEL_BG = 0xCC111622;
  public static final int DIVIDER = 0xFF232B3D;

  // Text
  public static final int TEXT_PRIMARY = 0xFFF1F5F9;
  public static final int TEXT_SECONDARY = 0xFF9AA8BE;
  public static final int TEXT_MUTED = 0xFF64748B;
  public static final int TEXT_GOLD = 0xFFFFD166;
  public static final int TEXT_ON_ACCENT = 0xFFFFFFFF;

  // Accents & states
  public static final int ACCENT = 0xFF4F8CFF;
  public static final int ACCENT_HOVER = 0xFF6AA0FF;
  public static final int ACCENT_SOFT = 0xFF1F3866;
  public static final int ACCENT_SOFT_HOVER = 0xFF294880;
  public static final int ACCENT_BORDER = 0xFF5A96FF;

  public static final int CHIP_BG = 0xFF1D2435;
  public static final int CHIP_HOVER = 0xFF273147;
  public static final int CHIP_BORDER = 0xFF333F58;

  public static final int TOGGLE_ON_BG = 0xFF1B5E38;
  public static final int TOGGLE_ON_HOVER = 0xFF227446;
  public static final int TOGGLE_ON_BORDER = 0xFF34D399;
  public static final int TOGGLE_ON_KNOB = 0xFF4ADE80;

  public static final int TOGGLE_OFF_BG = 0xFF252D3F;
  public static final int TOGGLE_OFF_HOVER = 0xFF313B52;
  public static final int TOGGLE_OFF_BORDER = 0xFF44506B;
  public static final int TOGGLE_OFF_KNOB = 0xFF94A3B8;

  public static final int DANGER_BG = 0xFF4B1E24;
  public static final int DANGER_HOVER = 0xFF662730;
  public static final int DANGER_BORDER = 0xFFEF5350;
  public static final int DANGER_TEXT = 0xFFFCA5A5;

  public static final int SLIDER_TRACK = 0xFF252E42;
  public static final int SLIDER_FILL = 0xFF4F8CFF;
  public static final int SLIDER_THUMB = 0xFFF8FAFC;

  public static final int INPUT_BG = 0xFF0E131D;
  public static final int INPUT_BORDER = 0xFF334155;
  public static final int INPUT_BORDER_FOCUSED = 0xFF5A96FF;
  public static final int INPUT_BORDER_ERROR = 0xFFEF5350;

  public static final int SCROLLBAR_TRACK = 0x44222A3C;
  public static final int SCROLLBAR_THUMB = 0xAA64748B;
  public static final int SCROLLBAR_THUMB_HOVER = 0xDD94A3B8;

  public static final int[] COLOR_PRESETS = {
    0xFFFFFF, // White
    0x00FF00, // Bright Green
    0xEE00FF, // Magenta
    0xFFFF00, // Yellow
    0xFF6600, // Orange
    0x38BDF8, // Sky Blue
    0xA855F7, // Purple
    0xF43F5E, // Rose
    0x2DD4BF, // Teal
    0xFDE68A // Warm Gold
  };

  public static boolean hit(int x, int y, int w, int h, double mouseX, double mouseY) {
    return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
  }

  public static void drawRect(
      GuiGraphicsExtractor g, int x, int y, int w, int h, int fillColor, int borderColor) {
    g.fill(x, y, x + w, y + h, fillColor);
    if ((borderColor >>> 24) != 0) {
      g.fill(x, y, x + w, y + 1, borderColor);
      g.fill(x, y + h - 1, x + w, y + h, borderColor);
      g.fill(x, y, x + 1, y + h, borderColor);
      g.fill(x + w - 1, y, x + w, y + h, borderColor);
    }
  }

  public static void drawChip(
      GuiGraphicsExtractor g,
      Font font,
      int x,
      int y,
      int w,
      int h,
      String label,
      boolean selected,
      boolean hovered) {
    int bg =
        selected ? (hovered ? ACCENT_SOFT_HOVER : ACCENT_SOFT) : (hovered ? CHIP_HOVER : CHIP_BG);
    int border = selected ? ACCENT_BORDER : CHIP_BORDER;
    int textColor = selected ? TEXT_ON_ACCENT : TEXT_PRIMARY;
    drawRect(g, x, y, w, h, bg, border);
    int textX = x + (w - font.width(label)) / 2;
    int textY = y + (h - font.lineHeight) / 2 + 1;
    g.text(font, label, textX, textY, textColor, false);
  }

  public static void drawActionButton(
      GuiGraphicsExtractor g,
      Font font,
      int x,
      int y,
      int w,
      int h,
      String label,
      boolean primary,
      boolean danger,
      boolean hovered) {
    int bg;
    int border;
    int textColor;
    if (danger) {
      bg = hovered ? DANGER_HOVER : DANGER_BG;
      border = DANGER_BORDER;
      textColor = DANGER_TEXT;
    } else if (primary) {
      bg = hovered ? ACCENT_HOVER : ACCENT;
      border = ACCENT_BORDER;
      textColor = TEXT_ON_ACCENT;
    } else {
      bg = hovered ? CHIP_HOVER : CHIP_BG;
      border = CHIP_BORDER;
      textColor = TEXT_PRIMARY;
    }
    drawRect(g, x, y, w, h, bg, border);
    int textX = x + (w - font.width(label)) / 2;
    int textY = y + (h - font.lineHeight) / 2 + 1;
    g.text(font, label, textX, textY, textColor, false);
  }

  public static void drawTogglePill(
      GuiGraphicsExtractor g,
      Font font,
      int x,
      int y,
      int w,
      int h,
      boolean enabled,
      String onLabel,
      String offLabel,
      boolean hovered) {
    int bg =
        enabled
            ? (hovered ? TOGGLE_ON_HOVER : TOGGLE_ON_BG)
            : (hovered ? TOGGLE_OFF_HOVER : TOGGLE_OFF_BG);
    int border = enabled ? TOGGLE_ON_BORDER : TOGGLE_OFF_BORDER;
    int knob = enabled ? TOGGLE_ON_KNOB : TOGGLE_OFF_KNOB;
    drawRect(g, x, y, w, h, bg, border);

    int knobSize = Math.max(6, h - 6);
    int knobX = enabled ? x + w - knobSize - 3 : x + 3;
    int knobY = y + (h - knobSize) / 2;
    g.fill(knobX, knobY, knobX + knobSize, knobY + knobSize, knob);

    String label = enabled ? onLabel : offLabel;
    int labelAreaX = enabled ? x + 4 : x + knobSize + 6;
    int labelAreaW = w - knobSize - 10;
    int textX = labelAreaX + Math.max(0, (labelAreaW - font.width(label)) / 2);
    int textY = y + (h - font.lineHeight) / 2 + 1;
    g.text(font, label, textX, textY, enabled ? TEXT_ON_ACCENT : TEXT_SECONDARY, false);
  }

  public static String formatHexRgb(int argb) {
    return String.format(Locale.ROOT, "#%06X", argb & 0x00FFFFFF);
  }

  /** Parses {@code #RRGGBB} or {@code RRGGBB} into an opaque ARGB int, or {@code null}. */
  public static Integer parseHexRgb(String text) {
    if (text == null) {
      return null;
    }
    String cleaned = text.trim();
    if (cleaned.startsWith("#")) {
      cleaned = cleaned.substring(1);
    }
    if (cleaned.length() != 6) {
      return null;
    }
    try {
      int rgb = Integer.parseInt(cleaned, 16);
      return 0xFF000000 | (rgb & 0x00FFFFFF);
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
