package com.chenweikeng.imf.nra.config.ui;

import com.chenweikeng.imf.nra.compat.MonkeycraftCompat;
import com.chenweikeng.imf.nra.config.AudioBoostReminderMode;
import com.chenweikeng.imf.nra.config.ClosestRideMode;
import com.chenweikeng.imf.nra.config.ConfigDefaults;
import com.chenweikeng.imf.nra.config.ConfigSetting;
import com.chenweikeng.imf.nra.config.CursorReleaseTiming;
import com.chenweikeng.imf.nra.config.FullbrightMode;
import com.chenweikeng.imf.nra.config.HideCrosshairMode;
import com.chenweikeng.imf.nra.config.MaxGoal;
import com.chenweikeng.imf.nra.config.ModConfig;
import com.chenweikeng.imf.nra.config.RideReportNotifyMode;
import com.chenweikeng.imf.nra.config.SortingRules;
import com.chenweikeng.imf.nra.config.StrategyHudRendererVersion;
import com.chenweikeng.imf.nra.config.TrackerDisplayMode;
import com.chenweikeng.imf.nra.config.WindowMinimizeTiming;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.ActionRow;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.CardSection;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.ColorRow;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.ImageItem;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.ImageStrip;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.Option;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.ProgressSummarySection;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.RideChecklistSection;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.SegmentedRow;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.SliderRow;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.SoundOption;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.SoundPickerSection;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.StrategyPreviewSection;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.ToggleRow;
import com.chenweikeng.imf.nra.config.ui.SettingsControls.TwoColumnSection;
import com.chenweikeng.imf.nra.ride.RideName;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/** Defines the 5 unified settings pages shared by regular settings and first-run guided mode. */
public final class SettingsPages {
  public record PageSpec(
      String navLabel, String title, String subtitle, PageContentBuilder contentBuilder) {}

  @FunctionalInterface
  public interface PageContentBuilder {
    List<SettingsSection> build(
        Minecraft client, Screen hostScreen, Consumer<String> soundPreviewer);
  }

  private static final List<SoundOption> CURATED_SOUNDS =
      List.of(
          new SoundOption("XP Orb Pick", "entity.experience_orb.pickup"),
          new SoundOption("Note Pling", "block.note_block.pling"),
          new SoundOption("Bell Use", "block.bell.use"),
          new SoundOption("Villager Hurt", "entity.villager.hurt"),
          new SoundOption("Entry Whistle", "entry.whistle"),
          new SoundOption("Fastpass Redeem", "fastpass.redeem"),
          new SoundOption("Pin Hoarder #1", "entity.parrot.imitate.vindicator"),
          new SoundOption("Pin Hoarder #2", "entity.vindicator.ambient"),
          new SoundOption("Achievement Unlock", "achievement.unlock"),
          new SoundOption("Magicpass Level Up", "magicpass.levelup"),
          new SoundOption("Enchant Table", "block.enchantment_table.use"),
          new SoundOption("Ride Complete", "ride.complete"));

  private static final List<RideName> DISNEYLAND_RIDES =
      List.of(
          RideName.ALICE_IN_WONDERLAND,
          RideName.ASTRO_ORBITOR,
          RideName.AUTOPIA,
          RideName.BIG_THUNDER_MOUNTAIN_RAILROAD,
          RideName.BUZZ_LIGHTYEAR_ASTRO_BLASTERS,
          RideName.CASEY_JR_CIRCUS_TRAIN,
          RideName.CHIP_N_DALES_GADGET_COASTER,
          RideName.DAVY_CROCKETTS_EXPLORER_CANOES,
          RideName.DISNEYLAND_MONORAIL,
          RideName.DISNEYLAND_RAILROAD,
          RideName.DUMBO_THE_FLYING_ELEPHANT,
          RideName.ENCHANTED_TIKI_ROOM,
          RideName.FINDING_NEMO_SUBMARINE_VOYAGE,
          RideName.GREAT_MOMENTS_WITH_MR_LINCOLN,
          RideName.HAUNTED_MANSION,
          RideName.INDIANA_JONES_ADVENTURE,
          RideName.JUNGLE_CRUISE,
          RideName.KING_ARTHUR_CARROUSEL,
          RideName.MAD_TEA_PARTY,
          RideName.MAIN_STREET_CARRIAGES,
          RideName.MATTERHORN_BOBSLEDS,
          RideName.MICKEY_AND_FRIENDS_PARKING_TRAM,
          RideName.MR_TOADS_WILD_RIDE,
          RideName.PEOPLEMOVER,
          RideName.PETER_PANS_FLIGHT,
          RideName.PINOCCHIOS_DARING_JOURNEY,
          RideName.PIRATES_OF_THE_CARIBBEAN,
          RideName.ROGER_RABBITS_CAR_TOON_SPIN,
          RideName.SNOW_WHITES_ENCHANTED_WISH,
          RideName.SPACE_MOUNTAIN,
          RideName.SPLASH_MOUNTAIN,
          RideName.STAR_WARS_RISE_OF_THE_RESISTANCE,
          RideName.STORYBOOK_LAND_CANAL_BOATS,
          RideName.THE_MANY_ADVENTURES_OF_WINNIE_THE_POOH,
          RideName.TIANAS_BAYOU_ADVENTURE,
          RideName.TOM_SAWYER_ISLAND_RAFTS);

  private static final List<RideName> DCA_RIDES =
      List.of(
          RideName.GOLDEN_ZEPHYR,
          RideName.GOOFYS_SKY_SCHOOL,
          RideName.GRIZZLY_RIVER_RUN,
          RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT,
          RideName.INCREDICOASTER,
          RideName.INSIDE_OUT_EMOTIONAL_WHIRLWIND,
          RideName.JESSIES_CRITTER_CAROUSEL,
          RideName.JUMPIN_JELLYFISH,
          RideName.LUIGIS_ROLICKIN_ROADSTERS,
          RideName.MATERS_JUNKYARD_JAMBOREE,
          RideName.MONSTERS_INC_MIKE_AND_SULLEY_TO_THE_RESCUE,
          RideName.PIXAR_PAL_AROUND,
          RideName.RADIATOR_SPRINGS_RACERS,
          RideName.RED_CAR_TROLLEY,
          RideName.SILLY_SYMPHONY_SWINGS,
          RideName.THE_LITTLE_MERMAID_ARIELS_UNDERSEA_ADVENTURE);

  private static final List<RideName> RETRO_RIDES =
      List.of(
          RideName.FLIKS_FLYERS,
          RideName.HEIMLICHS_CHEW_CHEW_TRAIN,
          RideName.THE_TWILIGHT_ZONE_TOWER_OF_TERROR);

  private static final List<RideName> SEASONAL_RIDES =
      List.of(
          RideName.HAUNTED_MANSION_HOLIDAY,
          RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK,
          RideName.HYPERSPACE_MOUNTAIN,
          RideName.THE_JINGLES_EXPRESS);

  private SettingsPages() {}

  public static List<PageSpec> all() {
    return List.of(
        new PageSpec(
            "Alerts & Audio",
            "Alerts & Audio",
            "Configure not-riding alerts, advance warnings, in-ride sound suppression, and OpenAudioMC.",
            SettingsPages::buildAlertsAudioPage),
        new PageSpec(
            "Autograb & Window",
            "Autograb & Window",
            "Visualize autograb zones and automate mouse release, window minimization, and /randomride.",
            SettingsPages::buildAutograbWindowPage),
        new PageSpec(
            "Visuals & HUD",
            "Visuals & HUD",
            "Control ride dimming, fullbright, HUD element visibility, quest radar, and ride enhancements.",
            SettingsPages::buildVisualsHudPage),
        new PageSpec(
            "Tracker",
            "Ride Tracker & Strategy Hub",
            "Track overall progress and customize the top-bar Strategy Hub, colors, and daily session stats.",
            SettingsPages::buildTrackerPage),
        new PageSpec(
            "Rides",
            "Rides & Overrides",
            "Choose which rides appear in your tracker and configure per-ride goals or advance warnings.",
            SettingsPages::buildRidesPage));
  }

  private static List<SettingsSection> buildAlertsAudioPage(
      Minecraft client, Screen host, Consumer<String> soundPreviewer) {
    ConfigSetting cfg = ModConfig.currentSetting;
    List<SettingsSection> sections = new ArrayList<>();

    sections.add(
        new CardSection(
            "Not-Riding Alert",
            "Plays a chime every 10 seconds if you are idle outside a ride or autograb zone.",
            List.of(
                new ToggleRow(
                    "Alert when not riding",
                    "Notify with a sound when you are not riding or autograbbing.",
                    () -> cfg.enabled,
                    v -> cfg.enabled = v),
                new ToggleRow(
                    "Flash app icon on alert",
                    "Bounce the macOS Dock icon or flash the Windows taskbar while unfocused or minimized.",
                    () -> cfg.systemAttentionOnAlert,
                    v -> cfg.systemAttentionOnAlert = v),
                new ActionRow(
                    "Advance notice before ride ends",
                    "Play a warning chime a few seconds before selected rides finish.",
                    () -> {
                      int count = cfg.advanceNoticeSeconds.size();
                      return count == 0 ? "Manage..." : "Manage (" + count + " set)";
                    },
                    () ->
                        client.setScreenAndShow(
                            RideValueOverridesScreen.advanceNotice(host, cfg, ModConfig::save))),
                new SoundPickerSection(
                    CURATED_SOUNDS, () -> cfg.soundId, v -> cfg.soundId = v, soundPreviewer))));

    sections.add(
        new CardSection(
            "In-Ride Audio & OpenAudioMC",
            "Manage game sounds during rides and keep your OpenAudioMC session connected for 1.25x rewards.",
            List.of(
                new ToggleRow(
                    "Suppress game sounds when riding",
                    "Mute vanilla Minecraft sounds while riding (for example loud explosions on DLRR or BTM) while keeping ride completion chimes.",
                    () -> cfg.silent,
                    v -> cfg.silent = v),
                new ToggleRow(
                    "Auto-connect OpenAudioMC",
                    "Automatically connect OpenAudioMC audio sessions in the background without opening a browser tab.",
                    () -> cfg.enableOpenAudioMc,
                    v -> cfg.enableOpenAudioMc = v),
                new ImageStrip(List.of(new ImageItem(tex("open-audio-mc.png"), 237, 90, null))),
                new SegmentedRow<>(
                    "Audio boost reminder",
                    "Show a MISSING AUDIO BOOST reminder in the action bar when OpenAudioMC is disconnected.",
                    List.of(
                        new Option<>(AudioBoostReminderMode.DISABLED, "Disabled"),
                        new Option<>(AudioBoostReminderMode.ONLY_WHEN_RIDING, "Only when riding"),
                        new Option<>(AudioBoostReminderMode.ALWAYS, "Always")),
                    () -> cfg.audioBoostReminderMode,
                    v -> cfg.audioBoostReminderMode = v),
                new ImageStrip(
                    List.of(
                        new ImageItem(tex("missing-audio-2.png"), 145, 36, null),
                        new ImageItem(tex("missing-audio-1.png"), 132, 23, null))))));

    return sections;
  }

  private static List<SettingsSection> buildAutograbWindowPage(
      Minecraft client, Screen host, Consumer<String> soundPreviewer) {
    ConfigSetting cfg = ModConfig.currentSetting;
    List<SettingsSection> sections = new ArrayList<>();

    sections.add(
        new CardSection(
            "Autograb Regions",
            "Highlight known autograb loading zones so you can see where automatic boarding triggers.",
            List.of(
                new ToggleRow(
                    "Show autograb regions",
                    "Draw glowing outlines around nearby autograb zones.",
                    () -> cfg.showAutograbRegions,
                    v -> cfg.showAutograbRegions = v),
                new ImageStrip(
                    List.of(
                        new ImageItem(tex("autograbregion.png"), 221, 159, "Zone outline"),
                        new ImageItem(
                            tex("autograbdetection.png"), 388, 25, "Status detection"))))));

    sections.add(
        new CardSection(
            "Cursor, Window & Shortcuts",
            "Automate cursor release and window focus so you can multitask while rides run.",
            List.of(
                new SegmentedRow<>(
                    "Cursor release timing",
                    "When to automatically ungrab the mouse cursor.",
                    List.of(
                        new Option<>(CursorReleaseTiming.NONE, "Never"),
                        new Option<>(CursorReleaseTiming.ON_ZONE_ENTRY, "On autograbbing"),
                        new Option<>(CursorReleaseTiming.ON_VEHICLE_MOUNT, "On ride start")),
                    () -> cfg.cursorReleaseTiming,
                    v -> cfg.cursorReleaseTiming = v),
                new ImageStrip(List.of(new ImageItem(tex("releasecursor.png"), 123, 105, null))),
                new SegmentedRow<>(
                    "Window minimize timing",
                    "When to automatically minimize the Minecraft window.",
                    List.of(
                        new Option<>(WindowMinimizeTiming.NONE, "Never"),
                        new Option<>(WindowMinimizeTiming.ON_ZONE_ENTRY, "On autograbbing"),
                        new Option<>(WindowMinimizeTiming.ON_VEHICLE_MOUNT, "On ride start")),
                    () -> cfg.minimizeWindow,
                    v -> cfg.minimizeWindow = v),
                new ImageStrip(List.of(new ImageItem(tex("minimize.png"), 118, 112, null))),
                new ToggleRow(
                    "Goal-aware /randomride",
                    "When enabled, /randomride warps to a random ride that still has an unfinished goal instead of any ride.",
                    () -> cfg.randomRideOverride,
                    v -> cfg.randomRideOverride = v))));

    if (MonkeycraftCompat.isAvailable()) {
      sections.add(
          new CardSection(
              "MonkeyCraft",
              "Controls for the optional MonkeyCraft companion integration.",
              List.of(
                  new ToggleRow(
                      "Hibernating when riding",
                      "Start MonkeyCraft hibernation automatically while on a ride.",
                      () -> cfg.hibernationWhenRiding,
                      v -> cfg.hibernationWhenRiding = v))));
    }

    return sections;
  }

  private static List<SettingsSection> buildVisualsHudPage(
      Minecraft client, Screen host, Consumer<String> soundPreviewer) {
    ConfigSetting cfg = ModConfig.currentSetting;
    List<SettingsSection> sections = new ArrayList<>();

    sections.add(
        new CardSection(
            "Ride Visuals & Indicators",
            "Adjust screen dimming, client-side brightness, and quest guidance indicators.",
            List.of(
                new ToggleRow(
                    "Dim the screen when riding",
                    "Apply a darkness/blindness veil during rides to reduce visual distraction while grinding.",
                    () -> cfg.blindWhenRiding,
                    v -> cfg.blindWhenRiding = v),
                new ImageStrip(
                    List.of(
                        new ImageItem(tex("blindness-no.png"), 120, 64, "Off"),
                        new ImageItem(tex("blindness-yes.png"), 120, 64, "On"))),
                new SegmentedRow<>(
                    "Fullbright",
                    "Client-side maximum brightness.",
                    List.of(
                        new Option<>(FullbrightMode.NONE, "None"),
                        new Option<>(FullbrightMode.ONLY_WHEN_RIDING, "Only when riding"),
                        new Option<>(FullbrightMode.ONLY_WHEN_NOT_RIDING, "Only when not riding"),
                        new Option<>(FullbrightMode.ALWAYS, "Always")),
                    () -> cfg.fullbrightMode,
                    v -> cfg.fullbrightMode = v),
                new ToggleRow(
                    "Show quest radar indicator",
                    "Display the purple directional radar crescent at the screen edge when a tracked quest collectible or NPC is nearby.",
                    () -> cfg.showQuestRadarIndicator,
                    v -> cfg.showQuestRadarIndicator = v))));

    sections.add(
        new CardSection(
            "Hide HUD Elements",
            "Declutter the screen while on ImagineFun. Ride tracking continues even if the scoreboard is hidden.",
            List.of(
                new TwoColumnSection(
                    List.of(
                        new ToggleRow(
                            "Scoreboard",
                            "Hide the right-side scoreboard.",
                            () -> cfg.hideScoreboard,
                            v -> cfg.hideScoreboard = v,
                            "Hidden",
                            "Visible"),
                        new ImageStrip(List.of(new ImageItem(tex("scoreboard.png"), 68, 93, null))),
                        new ToggleRow(
                            "Health bar",
                            "Hide player and vehicle hearts.",
                            () -> cfg.hideHealth,
                            v -> cfg.hideHealth = v,
                            "Hidden",
                            "Visible"),
                        new ImageStrip(List.of(new ImageItem(tex("healthbar.png"), 96, 43, null))),
                        new ToggleRow(
                            "Chat",
                            "Hide the in-game chat feed.",
                            () -> cfg.hideChat,
                            v -> cfg.hideChat = v,
                            "Hidden",
                            "Visible"),
                        new ToggleRow(
                            "XP level",
                            "Hide the experience level number.",
                            () -> cfg.hideExperienceLevel,
                            v -> cfg.hideExperienceLevel = v,
                            "Hidden",
                            "Visible")),
                    List.of(
                        new ToggleRow(
                            "Player name tags",
                            "Hide floating player name tags.",
                            () -> cfg.hideNameTag,
                            v -> cfg.hideNameTag = v,
                            "Hidden",
                            "Visible"),
                        new ImageStrip(List.of(new ImageItem(tex("nametag.png"), 110, 50, null))),
                        new ToggleRow(
                            "Hotbar",
                            "Hide the bottom item hotbar.",
                            () -> cfg.hideHotbar,
                            v -> cfg.hideHotbar = v,
                            "Hidden",
                            "Visible"),
                        new ImageStrip(List.of(new ImageItem(tex("hotbar.png"), 185, 51, null))),
                        new ToggleRow(
                            "Love potion messages",
                            "Suppress love potion chat announcements.",
                            () -> cfg.hideLovePotionMessages,
                            v -> cfg.hideLovePotionMessages = v,
                            "Hidden",
                            "Visible"),
                        new ImageStrip(
                            List.of(new ImageItem(tex("lovepotion.png"), 355, 33, null))))),
                new SegmentedRow<>(
                    "Hide crosshair",
                    "Hide the center-screen crosshair.",
                    List.of(
                        new Option<>(HideCrosshairMode.NONE, "Never"),
                        new Option<>(HideCrosshairMode.ONLY_WHEN_RIDING, "Only when riding"),
                        new Option<>(HideCrosshairMode.ALWAYS, "Always")),
                    () -> cfg.hideCrosshairMode,
                    v -> cfg.hideCrosshairMode = v))));

    sections.add(
        new CardSection(
            "Ride Modifications",
            "Client-side visual enhancements for coasters and Space Mountain (requires SmoothCoasters).",
            List.of(
                new ToggleRow(
                    "Space Mountain enhancements",
                    "Enable the cleaned-up dome, launch-tunnel effect, coaster track, projected starfield, and hidden show props.",
                    () -> cfg.spaceMountainEnhancements,
                    v -> cfg.spaceMountainEnhancements = v),
                new SliderRow(
                    "Coaster tilt multiplier",
                    "Scales SmoothCoasters camera banking in turns (1.00x = stock, 0.00x = level, 2.00x = double).",
                    0.0,
                    2.0,
                    0.05,
                    () -> cfg.coasterTiltMultiplier,
                    v -> cfg.coasterTiltMultiplier = Math.round(v * 100.0) / 100.0,
                    v -> String.format(Locale.ROOT, "%.2fx", v)))));

    return sections;
  }

  private static List<SettingsSection> buildTrackerPage(
      Minecraft client, Screen host, Consumer<String> soundPreviewer) {
    ConfigSetting cfg = ModConfig.currentSetting;
    List<SettingsSection> sections = new ArrayList<>();

    sections.add(
        new CardSection(
            "Overall Ride Progress",
            "Time-weighted progress across all visible rides toward 1K, 5K, and 10K milestones.",
            List.of(new ProgressSummarySection())));

    sections.add(
        new CardSection(
            "Strategy Hub Display",
            "Choose your preferred HUD layout and configure how the Strategy Hub appears on screen.",
            List.of(
                new SegmentedRow<>(
                    "HUD layout",
                    "Top Bar (Compact): animated strip at top edge · Top Bar (Detailed): full-width two-column bar · Floating Panel: centered upper panel.",
                    List.of(
                        new Option<>(
                            StrategyHudRendererVersion.V2,
                            StrategyHudRendererVersion.V2.displayName()),
                        new Option<>(
                            StrategyHudRendererVersion.V1,
                            StrategyHudRendererVersion.V1.displayName()),
                        new Option<>(
                            StrategyHudRendererVersion.V0,
                            StrategyHudRendererVersion.V0.displayName())),
                    () ->
                        cfg.strategyHudRendererVersion == null
                            ? ConfigDefaults.STRATEGY_HUD_RENDERER_VERSION
                            : cfg.strategyHudRendererVersion,
                    v -> cfg.strategyHudRendererVersion = v),
                new ImageStrip(
                    List.of(
                        new ImageItem(
                            tex("v2.png"), 273, 54, StrategyHudRendererVersion.V2.displayName()),
                        new ImageItem(
                            tex("v1.png"), 273, 54, StrategyHudRendererVersion.V1.displayName()),
                        new ImageItem(
                            tex("v0.png"), 273, 54, StrategyHudRendererVersion.V0.displayName()))),
                new SegmentedRow<>(
                    "Tracker display",
                    "When to render the Strategy Hub HUD.",
                    List.of(
                        new Option<>(TrackerDisplayMode.ALWAYS, "Always"),
                        new Option<>(TrackerDisplayMode.ONLY_WHEN_RIDING, "Only when riding"),
                        new Option<>(
                            TrackerDisplayMode.ONLY_WHEN_NOT_RIDING, "Only when not riding"),
                        new Option<>(TrackerDisplayMode.NEVER, "Never")),
                    () -> cfg.trackerDisplayMode,
                    v -> cfg.trackerDisplayMode = v),
                new SliderRow(
                    "HUD background opacity",
                    "Background opacity shared by the Strategy Hub and daily session stats box.",
                    0,
                    100,
                    1,
                    () -> cfg.hudBackgroundOpacity,
                    v -> cfg.hudBackgroundOpacity = (int) Math.round(v),
                    v -> (int) Math.round(v) + "%"),
                new SliderRow(
                    "Ride display count",
                    "Maximum number of rides listed in the top-bar Strategy Hub (0 = current ride only).",
                    0,
                    60,
                    1,
                    () -> cfg.rideDisplayCount,
                    v -> cfg.rideDisplayCount = (int) Math.round(v),
                    v -> (int) Math.round(v) + " rides"),
                new ToggleRow(
                    "Always use short ride names",
                    "Use short ride abbreviations even when full names fit.",
                    () -> cfg.displayShortName,
                    v -> cfg.displayShortName = v),
                new ToggleRow(
                    "Show 24h+ durations as total hours",
                    "Format long durations as total hours and minutes (e.g. 51h 14m instead of 2d 3h).",
                    () -> cfg.strategyHubUseTotalHours,
                    v -> cfg.strategyHubUseTotalHours = v),
                new StrategyPreviewSection())));

    sections.add(
        new CardSection(
            "Goals, Sorting & Filters",
            "Control target milestones, ordering, and which rides qualify for the Strategy Hub.",
            List.of(
                new SegmentedRow<>(
                    "Maximum ride goal",
                    "System milestone cap for rides without a per-ride override.",
                    List.of(
                        new Option<>(MaxGoal.K1, "1K"),
                        new Option<>(MaxGoal.K5, "5K"),
                        new Option<>(MaxGoal.K10, "10K")),
                    () -> cfg.maxGoal,
                    v -> cfg.maxGoal = v),
                new ActionRow(
                    "Per-ride max goal overrides",
                    "Set custom goal targets (such as 2500 or 5000) for specific rides.",
                    () -> {
                      int count = cfg.rideGoalOverrides.size();
                      return count == 0 ? "Manage..." : "Manage (" + count + " set)";
                    },
                    () ->
                        client.setScreenAndShow(
                            RideValueOverridesScreen.maxGoals(host, cfg, ModConfig::save))),
                new SegmentedRow<>(
                    "Sorting rule",
                    "How rides are ordered in the Strategy Hub.",
                    List.of(
                        new Option<>(SortingRules.NEXT_GOAL_ASC, "Next goal ASC"),
                        new Option<>(SortingRules.NEXT_GOAL_DESC, "Next goal DESC"),
                        new Option<>(SortingRules.TOTAL_TIME_ASC, "Max goal ASC"),
                        new Option<>(SortingRules.TOTAL_TIME_DESC, "Max goal DESC"),
                        new Option<>(SortingRules.RIDE_TIME_ASC, "Ride time ASC"),
                        new Option<>(SortingRules.RIDE_TIME_DESC, "Ride time DESC")),
                    () -> cfg.sortingRules,
                    v -> cfg.sortingRules = v),
                new SegmentedRow<>(
                    "Closest ride highlight",
                    "Highlight the ride station closest to your current position.",
                    List.of(
                        new Option<>(ClosestRideMode.ALWAYS, "Always"),
                        new Option<>(ClosestRideMode.ONLY_IN_PROGRESS, "Only in-progress"),
                        new Option<>(ClosestRideMode.NEVER, "Never")),
                    () -> cfg.closestRideMode,
                    v -> cfg.closestRideMode = v),
                new ToggleRow(
                    "Only show autograbbing rides",
                    "Filter the tracker to rides with autograbbing support.",
                    () -> cfg.onlyAutograbbing,
                    v -> cfg.onlyAutograbbing = v),
                new SliderRow(
                    "Minimum ride time filter",
                    "Hide rides shorter than this duration from the tracker (0 = no filter).",
                    0,
                    16,
                    1,
                    () -> cfg.minRideTimeMinutes == null ? 0 : cfg.minRideTimeMinutes,
                    v -> cfg.minRideTimeMinutes = (int) Math.round(v),
                    v -> {
                      int m = (int) Math.round(v);
                      return m == 0 ? "No filter" : m + " min";
                    }))));

    sections.add(
        new CardSection(
            "Tracker Colors",
            "Pick a preset swatch or type any #RRGGBB hex color for each Strategy Hub status.",
            List.of(
                new ColorRow(
                    "Normal ride",
                    null,
                    ConfigDefaults.TRACKER_NORMAL_COLOR,
                    () -> cfg.trackerNormalColor,
                    v -> cfg.trackerNormalColor = v),
                new ColorRow(
                    "Riding now",
                    null,
                    ConfigDefaults.TRACKER_RIDING_COLOR,
                    () -> cfg.trackerRidingColor,
                    v -> cfg.trackerRidingColor = v),
                new ColorRow(
                    "Autograbbing",
                    null,
                    ConfigDefaults.TRACKER_AUTOGRABBING_COLOR,
                    () -> cfg.trackerAutograbbingColor,
                    v -> cfg.trackerAutograbbingColor = v),
                new ColorRow(
                    "Closest ride",
                    null,
                    ConfigDefaults.TRACKER_CLOSEST_RIDE_COLOR,
                    () -> cfg.trackerClosestRideColor,
                    v -> cfg.trackerClosestRideColor = v),
                new ColorRow(
                    "Error text",
                    null,
                    ConfigDefaults.TRACKER_ERROR_COLOR,
                    () -> cfg.trackerErrorColor,
                    v -> cfg.trackerErrorColor = v))));

    sections.add(
        new CardSection(
            "Daily Session Stats & Reports",
            "Bottom-right daily counter and end-of-day ride report reminders.",
            List.of(
                new ToggleRow(
                    "Show daily session stats",
                    "Display today's ride count, ride time, minutes per hour, and streak in the bottom-right corner.",
                    () -> cfg.showSessionStats,
                    v -> cfg.showSessionStats = v),
                new ImageStrip(List.of(new ImageItem(tex("session-stats.png"), 228, 72, null))),
                new SegmentedRow<>(
                    "Daily ride report notification",
                    "How to notify you when a new daily ride report is ready.",
                    List.of(
                        new Option<>(RideReportNotifyMode.POPUP, "Popup"),
                        new Option<>(RideReportNotifyMode.CHAT, "Chat reminder"),
                        new Option<>(RideReportNotifyMode.NEVER, "Never")),
                    () -> cfg.rideReportNotifyMode,
                    v -> cfg.rideReportNotifyMode = v))));

    return sections;
  }

  private static List<SettingsSection> buildRidesPage(
      Minecraft client, Screen host, Consumer<String> soundPreviewer) {
    ConfigSetting cfg = ModConfig.currentSetting;
    List<SettingsSection> sections = new ArrayList<>();

    sections.add(
        new CardSection(
            "Per-Ride Overrides",
            "Fine-tune goal targets or pre-finish warning chimes for individual rides.",
            List.of(
                new ActionRow(
                    "Max goal overrides",
                    "Override the system max goal ("
                        + cfg.maxGoal.getDisplayName()
                        + ") for specific rides.",
                    () -> {
                      int count = cfg.rideGoalOverrides.size();
                      return count == 0 ? "Manage..." : "Manage (" + count + " set)";
                    },
                    () ->
                        client.setScreenAndShow(
                            RideValueOverridesScreen.maxGoals(host, cfg, ModConfig::save))),
                new ActionRow(
                    "Advance notice warnings",
                    "Play a warning chime a few seconds before selected rides finish.",
                    () -> {
                      int count = cfg.advanceNoticeSeconds.size();
                      return count == 0 ? "Manage..." : "Manage (" + count + " set)";
                    },
                    () ->
                        client.setScreenAndShow(
                            RideValueOverridesScreen.advanceNotice(host, cfg, ModConfig::save))))));

    sections.add(
        new CardSection(
            "Ride Visibility",
            "Checked rides are tracked in your Strategy Hub and overall progress bars.",
            List.of(
                new RideChecklistSection("Disneyland Park", DISNEYLAND_RIDES),
                new RideChecklistSection("Disney California Adventure", DCA_RIDES),
                new RideChecklistSection("Retro Rides", RETRO_RIDES),
                new RideChecklistSection("Seasonal Rides", SEASONAL_RIDES))));

    return sections;
  }

  private static Identifier tex(String name) {
    return Identifier.fromNamespaceAndPath("not-riding-alert", "textures/" + name);
  }
}
