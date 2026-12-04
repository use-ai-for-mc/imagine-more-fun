package com.chenweikeng.imf.nra.config.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.chenweikeng.imf.nra.config.ConfigDefaults;
import com.chenweikeng.imf.nra.config.StrategyHudRendererVersion;
import org.junit.jupiter.api.Test;

class SettingsThemeTest {
  @Test
  void formatsAndParsesHexRgbColors() {
    assertEquals("#8A00FF", SettingsTheme.formatHexRgb(0xFF8A00FF));
    assertEquals("#00FF00", SettingsTheme.formatHexRgb(0xFF00FF00));
    assertEquals(0xFF8A00FF, SettingsTheme.parseHexRgb("#8A00FF"));
    assertEquals(0xFF00FF00, SettingsTheme.parseHexRgb("00ff00"));
    assertEquals(0xFFFF6600, SettingsTheme.parseHexRgb(" #ff6600 "));
    assertNull(SettingsTheme.parseHexRgb(null));
    assertNull(SettingsTheme.parseHexRgb("#12345"));
    assertNull(SettingsTheme.parseHexRgb("#GGGGGG"));
    assertNull(SettingsTheme.parseHexRgb(""));
  }

  @Test
  void exposesFiveUnifiedSettingsPages() {
    assertEquals(5, SettingsPages.all().size());
  }

  @Test
  void gentleDefaultsDisableBlindingAndIdleAlertForNewPlayers() {
    assertFalse(ConfigDefaults.BLIND_WHEN_RIDING);
    assertFalse(ConfigDefaults.ENABLED);
  }

  @Test
  void strategyHubLayoutsHaveDescriptiveNames() {
    assertEquals("Top Bar (Compact)", StrategyHudRendererVersion.V2.displayName());
    assertEquals("Top Bar (Detailed)", StrategyHudRendererVersion.V1.displayName());
    assertEquals("Floating Panel", StrategyHudRendererVersion.V0.displayName());
  }
}
