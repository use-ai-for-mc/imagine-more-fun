package com.chenweikeng.imf.nra.config.ui;

import com.chenweikeng.imf.nra.config.ModConfig;
import com.chenweikeng.imf.nra.config.ui.SettingsPages.PageSpec;
import com.chenweikeng.imf.nra.report.ui.RideReportListScreen;
import com.chenweikeng.imf.nra.wizard.TutorialManager;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/**
 * Unified native settings screen for ImagineMoreFun.
 *
 * <p>Serves both regular configuration ({@code /imf}, Mod Menu) and first-run guided onboarding
 * ({@code /imf setup}, first join) from the exact same 5 pages without any external config library.
 */
public class ImfSettingsScreen extends Screen {
  private static final int SIDEBAR_W = 148;
  private static final int HEADER_H = 44;
  private static final int GUIDED_FOOTER_H = 40;
  private static final int CONTENT_PAD_X = 16;
  private static final int CONTENT_PAD_Y = 12;
  private static final int SECTION_GAP = 10;
  private static final int SCROLLBAR_W = 5;

  private static volatile Identifier previewingSoundId = null;

  private final Screen parent;
  private final boolean guidedMode;
  private final List<PageSpec> pages = SettingsPages.all();
  private final boolean[] visitedPages;

  private int activePageIndex;
  private List<SettingsSection> activeSections = List.of();
  private double scrollOffset = 0.0;
  private double maxScrollOffset = 0.0;
  private boolean draggingScrollbar = false;

  public static ImfSettingsScreen settings(Screen parent) {
    return new ImfSettingsScreen(parent, false, 0);
  }

  public static ImfSettingsScreen guided(Screen parent) {
    return new ImfSettingsScreen(parent, true, 0);
  }

  private ImfSettingsScreen(Screen parent, boolean guidedMode, int initialPage) {
    super(Component.literal(guidedMode ? "ImagineMoreFun Setup" : "ImagineMoreFun Settings"));
    this.parent = parent;
    this.guidedMode = guidedMode;
    this.activePageIndex = Math.max(0, Math.min(pages.size() - 1, initialPage));
    this.visitedPages = new boolean[pages.size()];
    this.visitedPages[this.activePageIndex] = true;
  }

  public static boolean isPreviewingSound(Identifier soundId) {
    return soundId != null && soundId.equals(previewingSoundId);
  }

  @Override
  protected void init() {
    super.init();
    rebuildPage();
  }

  private void rebuildPage() {
    if (minecraft == null) {
      return;
    }
    for (SettingsSection s : activeSections) {
      s.clearFocus();
    }
    PageSpec spec = pages.get(activePageIndex);
    activeSections = spec.contentBuilder().build(minecraft, this, this::playSoundPreview);
    updateScrollBounds();
  }

  private void switchPage(int index) {
    if (index < 0 || index >= pages.size() || index == activePageIndex) {
      return;
    }
    activePageIndex = index;
    visitedPages[index] = true;
    scrollOffset = 0.0;
    if (guidedMode) {
      TutorialManager.getInstance().goToPage(index);
    }
    rebuildPage();
  }

  private int contentX() {
    return SIDEBAR_W + CONTENT_PAD_X;
  }

  private int contentTop() {
    return HEADER_H;
  }

  private int contentBottom() {
    return guidedMode ? height - GUIDED_FOOTER_H : height;
  }

  private int contentWidth() {
    return Math.max(120, width - SIDEBAR_W - CONTENT_PAD_X * 2 - SCROLLBAR_W - 6);
  }

  private int measureContentHeight() {
    int cw = contentWidth();
    int total = CONTENT_PAD_Y;
    for (int i = 0; i < activeSections.size(); i++) {
      if (i > 0) {
        total += SECTION_GAP;
      }
      total += activeSections.get(i).measureHeight(font, cw);
    }
    return total + CONTENT_PAD_Y;
  }

  private void updateScrollBounds() {
    int viewportH = Math.max(1, contentBottom() - contentTop());
    int totalH = measureContentHeight();
    maxScrollOffset = Math.max(0.0, totalH - viewportH);
    scrollOffset = Math.max(0.0, Math.min(scrollOffset, maxScrollOffset));
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
    updateScrollBounds();

    // Backdrop
    g.fill(0, 0, width, height, SettingsTheme.BACKDROP);

    renderSidebar(g, mouseX, mouseY);
    renderHeader(g);
    renderContent(g, mouseX, mouseY);
    if (guidedMode) {
      renderGuidedFooter(g, mouseX, mouseY);
    }

    super.extractRenderState(g, mouseX, mouseY, delta);
  }

  private void renderSidebar(GuiGraphicsExtractor g, int mouseX, int mouseY) {
    g.fill(0, 0, SIDEBAR_W, height, SettingsTheme.SIDEBAR_BG);
    g.fill(SIDEBAR_W - 1, 0, SIDEBAR_W, height, SettingsTheme.CARD_BORDER);

    int x = 12;
    int innerW = SIDEBAR_W - 24;

    // Brand title
    g.text(
        font,
        Component.literal("ImagineMoreFun").withStyle(s -> s.withBold(true)),
        x,
        12,
        SettingsTheme.TEXT_PRIMARY,
        false);
    g.text(
        font,
        "v" + TutorialManager.getCurrentModVersion() + (guidedMode ? " · Setup" : ""),
        x,
        24,
        SettingsTheme.TEXT_MUTED,
        false);

    // Pinned Global Enable toggle
    int globalY = 40;
    boolean globalOn = ModConfig.currentSetting.globalEnable;
    boolean globalHover = SettingsTheme.hit(x, globalY, innerW, 20, mouseX, mouseY);
    SettingsTheme.drawTogglePill(
        g, font, x, globalY, innerW, 20, globalOn, "Mod ON", "Mod OFF", globalHover);

    g.fill(x, 68, x + innerW, 69, SettingsTheme.DIVIDER);

    // 5 Navigation items
    int navY = 76;
    int navH = 24;
    for (int i = 0; i < pages.size(); i++) {
      boolean active = i == activePageIndex;
      boolean hovered = SettingsTheme.hit(x, navY, innerW, navH, mouseX, mouseY);
      int bg =
          active ? SettingsTheme.ACCENT_SOFT : (hovered ? SettingsTheme.CHIP_HOVER : 0x00000000);
      int border = active ? SettingsTheme.ACCENT_BORDER : 0x00000000;
      if (bg != 0) {
        SettingsTheme.drawRect(g, x, navY, innerW, navH, bg, border);
      }
      if (active) {
        g.fill(x, navY + 3, x + 3, navY + navH - 3, SettingsTheme.ACCENT);
      }

      String prefix =
          guidedMode ? ((visitedPages[i] && i < activePageIndex) ? "✓ " : (i + 1) + ". ") : "";
      String label = font.plainSubstrByWidth(prefix + pages.get(i).navLabel(), innerW - 14);
      int textColor =
          active
              ? SettingsTheme.TEXT_ON_ACCENT
              : (hovered ? SettingsTheme.TEXT_PRIMARY : SettingsTheme.TEXT_SECONDARY);
      g.text(font, label, x + 8, navY + (navH - font.lineHeight) / 2 + 1, textColor, false);

      navY += navH + 3;
    }

    // Bottom utility buttons
    int btnH = 20;
    int bottomY = height - 12 - btnH;
    int doneY = bottomY;
    int resetY = doneY - btnH - 6;
    int reportsY = resetY - btnH - 6;

    g.fill(x, reportsY - 8, x + innerW, reportsY - 7, SettingsTheme.DIVIDER);

    SettingsTheme.drawActionButton(
        g,
        font,
        x,
        reportsY,
        innerW,
        btnH,
        "Ride Reports",
        false,
        false,
        SettingsTheme.hit(x, reportsY, innerW, btnH, mouseX, mouseY));
    SettingsTheme.drawActionButton(
        g,
        font,
        x,
        resetY,
        innerW,
        btnH,
        "Reset Defaults",
        false,
        true,
        SettingsTheme.hit(x, resetY, innerW, btnH, mouseX, mouseY));
    SettingsTheme.drawActionButton(
        g,
        font,
        x,
        doneY,
        innerW,
        btnH,
        guidedMode ? "Skip Setup" : "Done",
        !guidedMode,
        false,
        SettingsTheme.hit(x, doneY, innerW, btnH, mouseX, mouseY));
  }

  private void renderHeader(GuiGraphicsExtractor g) {
    g.fill(SIDEBAR_W, 0, width, HEADER_H, SettingsTheme.HEADER_BG);
    g.fill(SIDEBAR_W, HEADER_H - 1, width, HEADER_H, SettingsTheme.CARD_BORDER);

    PageSpec spec = pages.get(activePageIndex);
    int hx = contentX();
    g.text(
        font,
        Component.literal(spec.title()).withStyle(s -> s.withBold(true)),
        hx,
        10,
        SettingsTheme.TEXT_PRIMARY,
        false);
    String sub = font.plainSubstrByWidth(spec.subtitle(), Math.max(60, width - hx - 80));
    g.text(font, sub, hx, 24, SettingsTheme.TEXT_SECONDARY, false);

    if (guidedMode) {
      String stepBadge = "Step " + (activePageIndex + 1) + " / " + pages.size();
      int bw = font.width(stepBadge) + 12;
      int bx = width - CONTENT_PAD_X - bw;
      SettingsTheme.drawRect(
          g, bx, 12, bw, 18, SettingsTheme.ACCENT_SOFT, SettingsTheme.ACCENT_BORDER);
      g.text(font, stepBadge, bx + 6, 17, SettingsTheme.TEXT_ON_ACCENT, false);
    }
  }

  private void renderContent(GuiGraphicsExtractor g, int mouseX, int mouseY) {
    int top = contentTop();
    int bottom = contentBottom();
    int cx = contentX();
    int cw = contentWidth();

    boolean mouseInViewport = mouseX >= SIDEBAR_W && mouseY >= top && mouseY < bottom;
    int effMouseX = mouseInViewport ? mouseX : -10000;
    int effMouseY = mouseInViewport ? mouseY : -10000;

    g.enableScissor(SIDEBAR_W, top, width, bottom);

    int curY = top + CONTENT_PAD_Y - (int) Math.round(scrollOffset);
    for (int i = 0; i < activeSections.size(); i++) {
      if (i > 0) {
        curY += SECTION_GAP;
      }
      SettingsSection section = activeSections.get(i);
      int sh = section.measureHeight(font, cw);
      if (curY + sh > top && curY < bottom) {
        section.render(g, font, cx, curY, cw, effMouseX, effMouseY);
      }
      curY += sh;
    }

    g.disableScissor();

    // Scrollbar
    if (maxScrollOffset > 0.0) {
      int sbX = width - SCROLLBAR_W - 6;
      int trackTop = top + 6;
      int trackH = Math.max(20, bottom - top - 12);
      g.fill(sbX, trackTop, sbX + SCROLLBAR_W, trackTop + trackH, SettingsTheme.SCROLLBAR_TRACK);

      int viewportH = bottom - top;
      int totalH = viewportH + (int) Math.round(maxScrollOffset);
      int thumbH = Math.max(24, (int) Math.round(trackH * ((double) viewportH / totalH)));
      int thumbY =
          trackTop + (int) Math.round((trackH - thumbH) * (scrollOffset / maxScrollOffset));
      boolean hoverThumb =
          draggingScrollbar
              || SettingsTheme.hit(sbX - 2, thumbY, SCROLLBAR_W + 4, thumbH, mouseX, mouseY);
      g.fill(
          sbX,
          thumbY,
          sbX + SCROLLBAR_W,
          thumbY + thumbH,
          hoverThumb ? SettingsTheme.SCROLLBAR_THUMB_HOVER : SettingsTheme.SCROLLBAR_THUMB);
    }
  }

  private void renderGuidedFooter(GuiGraphicsExtractor g, int mouseX, int mouseY) {
    int fy = height - GUIDED_FOOTER_H;
    g.fill(SIDEBAR_W, fy, width, height, SettingsTheme.FOOTER_BG);
    g.fill(SIDEBAR_W, fy, width, fy + 1, SettingsTheme.CARD_BORDER);

    int btnY = fy + 10;
    int btnH = 20;
    int btnW = 86;
    int leftX = SIDEBAR_W + CONTENT_PAD_X;
    int rightX = width - CONTENT_PAD_X - btnW;

    if (activePageIndex > 0) {
      SettingsTheme.drawActionButton(
          g,
          font,
          leftX,
          btnY,
          btnW,
          btnH,
          "< Back",
          false,
          false,
          SettingsTheme.hit(leftX, btnY, btnW, btnH, mouseX, mouseY));
    }

    boolean isLast = activePageIndex >= pages.size() - 1;
    SettingsTheme.drawActionButton(
        g,
        font,
        rightX,
        btnY,
        btnW,
        btnH,
        isLast ? "Finish" : "Next >",
        true,
        false,
        SettingsTheme.hit(rightX, btnY, btnW, btnH, mouseX, mouseY));
  }

  @Override
  public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
    if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
      double mx = event.x();
      double my = event.y();

      // Sidebar clicks
      if (mx < SIDEBAR_W) {
        clearAllFocus();
        if (handleSidebarClick(mx, my)) {
          return true;
        }
        return super.mouseClicked(event, doubleClick);
      }

      // Guided footer clicks
      if (guidedMode && my >= contentBottom()) {
        clearAllFocus();
        if (handleGuidedFooterClick(mx, my)) {
          return true;
        }
        return super.mouseClicked(event, doubleClick);
      }

      // Scrollbar click/drag
      if (maxScrollOffset > 0.0 && my >= contentTop() && my < contentBottom()) {
        int sbX = width - SCROLLBAR_W - 6;
        if (mx >= sbX - 3 && mx <= sbX + SCROLLBAR_W + 3) {
          draggingScrollbar = true;
          updateScrollFromMouse(my);
          return true;
        }
      }

      // Viewport content clicks
      if (my >= contentTop() && my < contentBottom()) {
        int cx = contentX();
        int cw = contentWidth();
        int curY = contentTop() + CONTENT_PAD_Y - (int) Math.round(scrollOffset);
        boolean handled = false;
        for (int i = 0; i < activeSections.size(); i++) {
          if (i > 0) {
            curY += SECTION_GAP;
          }
          SettingsSection section = activeSections.get(i);
          int sh = section.measureHeight(font, cw);
          if (!handled && section.mouseClicked(font, cx, curY, cw, mx, my, event.button())) {
            handled = true;
            // Clear focus on sibling sections when one takes interaction.
            for (int j = 0; j < activeSections.size(); j++) {
              if (j != i) {
                activeSections.get(j).clearFocus();
              }
            }
          }
          curY += sh;
        }
        if (handled) {
          return true;
        }
        clearAllFocus();
      }
    }
    return super.mouseClicked(event, doubleClick);
  }

  @Override
  public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
    if (draggingScrollbar) {
      updateScrollFromMouse(event.y());
      return true;
    }
    int cx = contentX();
    int cw = contentWidth();
    int curY = contentTop() + CONTENT_PAD_Y - (int) Math.round(scrollOffset);
    for (int i = 0; i < activeSections.size(); i++) {
      if (i > 0) {
        curY += SECTION_GAP;
      }
      SettingsSection section = activeSections.get(i);
      if (section.mouseDragged(font, cx, curY, cw, event.x(), event.y(), event.button())) {
        return true;
      }
      curY += section.measureHeight(font, cw);
    }
    return super.mouseDragged(event, dx, dy);
  }

  @Override
  public boolean mouseReleased(MouseButtonEvent event) {
    draggingScrollbar = false;
    for (SettingsSection section : activeSections) {
      section.mouseReleased();
    }
    return super.mouseReleased(event);
  }

  @Override
  public boolean mouseScrolled(
      double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
    if (mouseX >= SIDEBAR_W && maxScrollOffset > 0.0) {
      scrollOffset = Math.max(0.0, Math.min(maxScrollOffset, scrollOffset - verticalAmount * 24.0));
      return true;
    }
    return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
  }

  @Override
  public boolean keyPressed(KeyEvent event) {
    for (SettingsSection section : activeSections) {
      if (section.keyPressed(event)) {
        return true;
      }
    }
    return super.keyPressed(event);
  }

  @Override
  public boolean charTyped(CharacterEvent event) {
    for (SettingsSection section : activeSections) {
      if (section.charTyped(event)) {
        return true;
      }
    }
    return super.charTyped(event);
  }

  private boolean handleSidebarClick(double mx, double my) {
    int x = 12;
    int innerW = SIDEBAR_W - 24;

    if (SettingsTheme.hit(x, 40, innerW, 20, mx, my)) {
      ModConfig.currentSetting.globalEnable = !ModConfig.currentSetting.globalEnable;
      ModConfig.save();
      return true;
    }

    int navY = 76;
    int navH = 24;
    for (int i = 0; i < pages.size(); i++) {
      if (SettingsTheme.hit(x, navY, innerW, navH, mx, my)) {
        switchPage(i);
        return true;
      }
      navY += navH + 3;
    }

    int btnH = 20;
    int doneY = height - 12 - btnH;
    int resetY = doneY - btnH - 6;
    int reportsY = resetY - btnH - 6;

    if (SettingsTheme.hit(x, reportsY, innerW, btnH, mx, my)) {
      minecraft.setScreenAndShow(new RideReportListScreen(this));
      return true;
    }
    if (SettingsTheme.hit(x, resetY, innerW, btnH, mx, my)) {
      minecraft.setScreenAndShow(
          new ConfirmScreen(
              confirmed -> {
                if (confirmed) {
                  ModConfig.resetToDefaults();
                }
                minecraft.setScreenAndShow(this);
              },
              Component.literal("Reset ImagineMoreFun Settings"),
              Component.literal("Reset all settings to their default values?")));
      return true;
    }
    if (SettingsTheme.hit(x, doneY, innerW, btnH, mx, my)) {
      if (guidedMode) {
        TutorialManager.getInstance().finishTutorial();
      }
      onClose();
      return true;
    }
    return false;
  }

  private boolean handleGuidedFooterClick(double mx, double my) {
    int fy = height - GUIDED_FOOTER_H;
    int btnY = fy + 10;
    int btnH = 20;
    int btnW = 86;
    int leftX = SIDEBAR_W + CONTENT_PAD_X;
    int rightX = width - CONTENT_PAD_X - btnW;

    if (activePageIndex > 0 && SettingsTheme.hit(leftX, btnY, btnW, btnH, mx, my)) {
      switchPage(activePageIndex - 1);
      return true;
    }
    if (SettingsTheme.hit(rightX, btnY, btnW, btnH, mx, my)) {
      if (activePageIndex < pages.size() - 1) {
        switchPage(activePageIndex + 1);
      } else {
        TutorialManager.getInstance().finishTutorial();
        onClose();
      }
      return true;
    }
    return false;
  }

  private void updateScrollFromMouse(double mouseY) {
    int trackTop = contentTop() + 6;
    int trackH = Math.max(1, contentBottom() - contentTop() - 12);
    double fraction = Math.clamp((mouseY - trackTop) / trackH, 0.0, 1.0);
    scrollOffset = fraction * maxScrollOffset;
  }

  private void clearAllFocus() {
    for (SettingsSection section : activeSections) {
      section.clearFocus();
    }
  }

  private void playSoundPreview(String soundId) {
    if (minecraft == null || minecraft.player == null || minecraft.level == null) {
      return;
    }
    Identifier id = Identifier.tryParse(soundId);
    if (id == null) {
      id = Identifier.fromNamespaceAndPath("minecraft", "entity.experience_orb.pickup");
    }
    if (minecraft.getSoundManager().getSoundEvent(id) == null) {
      id = Identifier.fromNamespaceAndPath("minecraft", "entity.experience_orb.pickup");
    }
    previewingSoundId = id;
    try {
      minecraft.level.playSound(
          minecraft.player,
          minecraft.player.getX(),
          minecraft.player.getY(),
          minecraft.player.getZ(),
          SoundEvent.createVariableRangeEvent(id),
          SoundSource.MASTER,
          1.0F,
          1.0F);
    } finally {
      previewingSoundId = null;
    }
  }

  @Override
  public void onClose() {
    clearAllFocus();
    ModConfig.save();
    if (minecraft != null) {
      minecraft.setScreenAndShow(parent);
    }
  }
}
