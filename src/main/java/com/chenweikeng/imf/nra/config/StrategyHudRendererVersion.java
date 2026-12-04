package com.chenweikeng.imf.nra.config;

/**
 * Available Strategy Hub HUD layouts.
 *
 * <p>Enum constant names ({@code V0}, {@code V1}, {@code V2}) are preserved for backwards
 * compatibility with existing {@code nra-config.json} files; UI surfaces display {@link
 * #displayName()}.
 */
public enum StrategyHudRendererVersion {
  V2("Top Bar (Compact)", "Compact animated bar pinned to the top edge"),
  V1("Top Bar (Detailed)", "Full-width two-column bar pinned to the top edge"),
  V0("Floating Panel", "Centered floating panel in the upper screen with full details");

  private final String displayName;
  private final String description;

  StrategyHudRendererVersion(String displayName, String description) {
    this.displayName = displayName;
    this.description = description;
  }

  public String displayName() {
    return displayName;
  }

  public String description() {
    return description;
  }
}
