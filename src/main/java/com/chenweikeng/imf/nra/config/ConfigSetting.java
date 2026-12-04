package com.chenweikeng.imf.nra.config;

import com.chenweikeng.imf.nra.ride.RideName;
import com.google.gson.annotations.JsonAdapter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class ConfigSetting {
  public boolean globalEnable = ConfigDefaults.GLOBAL_ENABLE;
  public boolean enabled = ConfigDefaults.ENABLED;
  public boolean systemAttentionOnAlert = ConfigDefaults.SYSTEM_ATTENTION_ON_ALERT;
  public String soundId = ConfigDefaults.SOUND_ID;
  public boolean blindWhenRiding = ConfigDefaults.BLIND_WHEN_RIDING;
  public FullbrightMode fullbrightMode = ConfigDefaults.FULLBRIGHT_MODE;
  public CursorReleaseTiming cursorReleaseTiming = ConfigDefaults.CURSOR_RELEASE_TIMING;
  public boolean silent = ConfigDefaults.SILENT;
  public Integer minRideTimeMinutes = ConfigDefaults.MIN_RIDE_TIME_MINUTES;
  public int rideDisplayCount = ConfigDefaults.RIDE_DISPLAY_COUNT;
  public HashSet<String> hiddenRides = defaultHiddenRides();
  public boolean hideScoreboard = ConfigDefaults.HIDE_SCOREBOARD;
  public boolean hideChat = ConfigDefaults.HIDE_CHAT;
  public boolean hideHealth = ConfigDefaults.HIDE_HEALTH;
  public boolean hideNameTag = ConfigDefaults.HIDE_NAME_TAG;
  public boolean hideHotbar = ConfigDefaults.HIDE_HOTBAR;
  public boolean hideExperienceLevel = ConfigDefaults.HIDE_EXPERIENCE_LEVEL;
  public boolean onlyAutograbbing = ConfigDefaults.ONLY_AUTOGRABBING;
  public boolean hideLovePotionMessages = ConfigDefaults.HIDE_LOVE_POTION_MESSAGES;
  public boolean displayShortName = ConfigDefaults.DISPLAY_SHORT_NAME;
  public boolean showAutograbRegions = ConfigDefaults.SHOW_AUTOGRAB_REGIONS;
  public boolean showQuestRadarIndicator = ConfigDefaults.SHOW_QUEST_RADAR_INDICATOR;
  public int hudBackgroundOpacity = ConfigDefaults.HUD_BACKGROUND_OPACITY;
  public WindowMinimizeTiming minimizeWindow = ConfigDefaults.MINIMIZE_WINDOW;
  public boolean hibernationWhenRiding = ConfigDefaults.HIBERNATION_WHEN_RIDING;
  public StrategyHudRendererVersion strategyHudRendererVersion =
      ConfigDefaults.STRATEGY_HUD_RENDERER_VERSION;
  public boolean strategyHubUseTotalHours = ConfigDefaults.STRATEGY_HUB_USE_TOTAL_HOURS;
  public int trackerNormalColor = ConfigDefaults.TRACKER_NORMAL_COLOR;
  public int trackerAutograbbingColor = ConfigDefaults.TRACKER_AUTOGRABBING_COLOR;
  public int trackerRidingColor = ConfigDefaults.TRACKER_RIDING_COLOR;
  public int trackerErrorColor = ConfigDefaults.TRACKER_ERROR_COLOR;
  public int trackerClosestRideColor = ConfigDefaults.TRACKER_CLOSEST_RIDE_COLOR;
  public ClosestRideMode closestRideMode = ConfigDefaults.CLOSEST_RIDE_MODE;
  public AudioBoostReminderMode audioBoostReminderMode = ConfigDefaults.AUDIO_BOOST_REMINDER_MODE;
  public HideCrosshairMode hideCrosshairMode = ConfigDefaults.HIDE_CROSSHAIR_MODE;
  public TrackerDisplayMode trackerDisplayMode = ConfigDefaults.TRACKER_DISPLAY_MODE;
  public MaxGoal maxGoal = ConfigDefaults.MAX_GOAL;

  @JsonAdapter(RideIntMapAdapter.class)
  public Map<String, Integer> rideGoalOverrides = new HashMap<>();

  public SortingRules sortingRules = ConfigDefaults.SORTING_RULES;

  @JsonAdapter(RideIntMapAdapter.class)
  public Map<String, Integer> advanceNoticeSeconds = new HashMap<>();

  public boolean showSessionStats = ConfigDefaults.SHOW_SESSION_STATS;
  public boolean enableOpenAudioMc = ConfigDefaults.ENABLE_OPEN_AUDIO_MC;
  public RideReportNotifyMode rideReportNotifyMode = ConfigDefaults.RIDE_REPORT_NOTIFY_MODE;
  public boolean randomRideOverride = ConfigDefaults.RANDOM_RIDE_OVERRIDE;
  public boolean spaceMountainEnhancements = ConfigDefaults.SPACE_MOUNTAIN_ENHANCEMENTS;
  public double coasterTiltMultiplier = ConfigDefaults.COASTER_TILT_MULTIPLIER;

  private static HashSet<String> defaultHiddenRides() {
    // Seasonal replacement overlays default hidden because their base facilities are visible and
    // SeasonalRideSchedule swaps them in automatically when active. Standalone seasonal rides such
    // as The Jingles Express are gated by SeasonalRideSchedule.isAvailable instead so they appear
    // while active and disappear once their season ends unless the user hides them explicitly.
    return new HashSet<>(
        Arrays.stream(RideName.values())
            .filter(r -> r.isSeasonal() && r != RideName.THE_JINGLES_EXPRESS)
            .map(RideName::toMatchString)
            .collect(Collectors.toSet()));
  }

  public int getAdvanceNoticeSeconds(RideName ride) {
    return advanceNoticeSeconds.getOrDefault(ride.toMatchString(), 0);
  }

  /**
   * Returns the effective maximum ride goal for the given ride: the per-ride override if one is
   * set, otherwise the global {@link #maxGoal}.
   */
  public int getMaxGoalForRide(RideName ride) {
    Integer override = rideGoalOverrides.get(ride.toMatchString());
    if (override != null && override > 0) {
      return override;
    }
    return maxGoal.getValue();
  }

  public void resetToDefaults() {
    globalEnable = ConfigDefaults.GLOBAL_ENABLE;
    enabled = ConfigDefaults.ENABLED;
    systemAttentionOnAlert = ConfigDefaults.SYSTEM_ATTENTION_ON_ALERT;
    soundId = ConfigDefaults.SOUND_ID;
    blindWhenRiding = ConfigDefaults.BLIND_WHEN_RIDING;
    fullbrightMode = ConfigDefaults.FULLBRIGHT_MODE;
    cursorReleaseTiming = ConfigDefaults.CURSOR_RELEASE_TIMING;
    silent = ConfigDefaults.SILENT;
    minRideTimeMinutes = ConfigDefaults.MIN_RIDE_TIME_MINUTES;
    rideDisplayCount = ConfigDefaults.RIDE_DISPLAY_COUNT;
    hiddenRides = defaultHiddenRides();
    hideScoreboard = ConfigDefaults.HIDE_SCOREBOARD;
    hideChat = ConfigDefaults.HIDE_CHAT;
    hideHealth = ConfigDefaults.HIDE_HEALTH;
    hideNameTag = ConfigDefaults.HIDE_NAME_TAG;
    hideHotbar = ConfigDefaults.HIDE_HOTBAR;
    hideExperienceLevel = ConfigDefaults.HIDE_EXPERIENCE_LEVEL;
    onlyAutograbbing = ConfigDefaults.ONLY_AUTOGRABBING;
    hideLovePotionMessages = ConfigDefaults.HIDE_LOVE_POTION_MESSAGES;
    displayShortName = ConfigDefaults.DISPLAY_SHORT_NAME;
    showAutograbRegions = ConfigDefaults.SHOW_AUTOGRAB_REGIONS;
    showQuestRadarIndicator = ConfigDefaults.SHOW_QUEST_RADAR_INDICATOR;
    hudBackgroundOpacity = ConfigDefaults.HUD_BACKGROUND_OPACITY;
    minimizeWindow = ConfigDefaults.MINIMIZE_WINDOW;
    hibernationWhenRiding = ConfigDefaults.HIBERNATION_WHEN_RIDING;
    strategyHudRendererVersion = ConfigDefaults.STRATEGY_HUD_RENDERER_VERSION;
    strategyHubUseTotalHours = ConfigDefaults.STRATEGY_HUB_USE_TOTAL_HOURS;
    trackerNormalColor = ConfigDefaults.TRACKER_NORMAL_COLOR;
    trackerAutograbbingColor = ConfigDefaults.TRACKER_AUTOGRABBING_COLOR;
    trackerRidingColor = ConfigDefaults.TRACKER_RIDING_COLOR;
    trackerErrorColor = ConfigDefaults.TRACKER_ERROR_COLOR;
    trackerClosestRideColor = ConfigDefaults.TRACKER_CLOSEST_RIDE_COLOR;
    closestRideMode = ConfigDefaults.CLOSEST_RIDE_MODE;
    audioBoostReminderMode = ConfigDefaults.AUDIO_BOOST_REMINDER_MODE;
    hideCrosshairMode = ConfigDefaults.HIDE_CROSSHAIR_MODE;
    trackerDisplayMode = ConfigDefaults.TRACKER_DISPLAY_MODE;
    maxGoal = ConfigDefaults.MAX_GOAL;
    rideGoalOverrides = new HashMap<>();
    sortingRules = ConfigDefaults.SORTING_RULES;
    advanceNoticeSeconds = new HashMap<>();
    showSessionStats = ConfigDefaults.SHOW_SESSION_STATS;
    enableOpenAudioMc = ConfigDefaults.ENABLE_OPEN_AUDIO_MC;
    rideReportNotifyMode = ConfigDefaults.RIDE_REPORT_NOTIFY_MODE;
    randomRideOverride = ConfigDefaults.RANDOM_RIDE_OVERRIDE;
    spaceMountainEnhancements = ConfigDefaults.SPACE_MOUNTAIN_ENHANCEMENTS;
    coasterTiltMultiplier = ConfigDefaults.COASTER_TILT_MULTIPLIER;
  }

  public ConfigSetting copy() {
    ConfigSetting copy = new ConfigSetting();
    copy.globalEnable = this.globalEnable;
    copy.enabled = this.enabled;
    copy.systemAttentionOnAlert = this.systemAttentionOnAlert;
    copy.soundId = this.soundId;
    copy.blindWhenRiding = this.blindWhenRiding;
    copy.fullbrightMode = this.fullbrightMode;
    copy.cursorReleaseTiming = this.cursorReleaseTiming;
    copy.silent = this.silent;
    copy.minRideTimeMinutes = this.minRideTimeMinutes;
    copy.rideDisplayCount = this.rideDisplayCount;
    copy.hiddenRides = this.hiddenRides != null ? new HashSet<>(this.hiddenRides) : new HashSet<>();
    copy.hideScoreboard = this.hideScoreboard;
    copy.hideChat = this.hideChat;
    copy.hideHealth = this.hideHealth;
    copy.hideNameTag = this.hideNameTag;
    copy.hideHotbar = this.hideHotbar;
    copy.hideExperienceLevel = this.hideExperienceLevel;
    copy.onlyAutograbbing = this.onlyAutograbbing;
    copy.hideLovePotionMessages = this.hideLovePotionMessages;
    copy.displayShortName = this.displayShortName;
    copy.showAutograbRegions = this.showAutograbRegions;
    copy.showQuestRadarIndicator = this.showQuestRadarIndicator;
    copy.hudBackgroundOpacity = this.hudBackgroundOpacity;
    copy.minimizeWindow = this.minimizeWindow;
    copy.hibernationWhenRiding = this.hibernationWhenRiding;
    copy.strategyHudRendererVersion = this.strategyHudRendererVersion;
    copy.strategyHubUseTotalHours = this.strategyHubUseTotalHours;
    copy.trackerNormalColor = this.trackerNormalColor;
    copy.trackerAutograbbingColor = this.trackerAutograbbingColor;
    copy.trackerRidingColor = this.trackerRidingColor;
    copy.trackerErrorColor = this.trackerErrorColor;
    copy.trackerClosestRideColor = this.trackerClosestRideColor;
    copy.closestRideMode = this.closestRideMode;
    copy.audioBoostReminderMode = this.audioBoostReminderMode;
    copy.hideCrosshairMode = this.hideCrosshairMode;
    copy.trackerDisplayMode = this.trackerDisplayMode;
    copy.maxGoal = this.maxGoal;
    copy.rideGoalOverrides =
        this.rideGoalOverrides != null ? new HashMap<>(this.rideGoalOverrides) : new HashMap<>();
    copy.sortingRules = this.sortingRules;
    copy.advanceNoticeSeconds =
        this.advanceNoticeSeconds != null
            ? new HashMap<>(this.advanceNoticeSeconds)
            : new HashMap<>();
    copy.showSessionStats = this.showSessionStats;
    copy.enableOpenAudioMc = this.enableOpenAudioMc;
    copy.rideReportNotifyMode = this.rideReportNotifyMode;
    copy.randomRideOverride = this.randomRideOverride;
    copy.spaceMountainEnhancements = this.spaceMountainEnhancements;
    copy.coasterTiltMultiplier = this.coasterTiltMultiplier;
    return copy;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    ConfigSetting that = (ConfigSetting) o;
    return globalEnable == that.globalEnable
        && enabled == that.enabled
        && systemAttentionOnAlert == that.systemAttentionOnAlert
        && blindWhenRiding == that.blindWhenRiding
        && fullbrightMode == that.fullbrightMode
        && cursorReleaseTiming == that.cursorReleaseTiming
        && silent == that.silent
        && rideDisplayCount == that.rideDisplayCount
        && hideScoreboard == that.hideScoreboard
        && hideChat == that.hideChat
        && hideHealth == that.hideHealth
        && hideNameTag == that.hideNameTag
        && hideHotbar == that.hideHotbar
        && hideExperienceLevel == that.hideExperienceLevel
        && onlyAutograbbing == that.onlyAutograbbing
        && displayShortName == that.displayShortName
        && showAutograbRegions == that.showAutograbRegions
        && showQuestRadarIndicator == that.showQuestRadarIndicator
        && hudBackgroundOpacity == that.hudBackgroundOpacity
        && minimizeWindow == that.minimizeWindow
        && hibernationWhenRiding == that.hibernationWhenRiding
        && hideLovePotionMessages == that.hideLovePotionMessages
        && strategyHudRendererVersion == that.strategyHudRendererVersion
        && strategyHubUseTotalHours == that.strategyHubUseTotalHours
        && trackerNormalColor == that.trackerNormalColor
        && trackerAutograbbingColor == that.trackerAutograbbingColor
        && trackerRidingColor == that.trackerRidingColor
        && trackerErrorColor == that.trackerErrorColor
        && trackerClosestRideColor == that.trackerClosestRideColor
        && closestRideMode == that.closestRideMode
        && audioBoostReminderMode == that.audioBoostReminderMode
        && hideCrosshairMode == that.hideCrosshairMode
        && trackerDisplayMode == that.trackerDisplayMode
        && maxGoal == that.maxGoal
        && sortingRules == that.sortingRules
        && showSessionStats == that.showSessionStats
        && enableOpenAudioMc == that.enableOpenAudioMc
        && rideReportNotifyMode == that.rideReportNotifyMode
        && randomRideOverride == that.randomRideOverride
        && spaceMountainEnhancements == that.spaceMountainEnhancements
        && Double.compare(coasterTiltMultiplier, that.coasterTiltMultiplier) == 0
        && Objects.equals(soundId, that.soundId)
        && Objects.equals(minRideTimeMinutes, that.minRideTimeMinutes)
        && Objects.equals(hiddenRides, that.hiddenRides)
        && Objects.equals(rideGoalOverrides, that.rideGoalOverrides)
        && Objects.equals(advanceNoticeSeconds, that.advanceNoticeSeconds);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        globalEnable,
        enabled,
        systemAttentionOnAlert,
        soundId,
        blindWhenRiding,
        fullbrightMode,
        cursorReleaseTiming,
        silent,
        minRideTimeMinutes,
        rideDisplayCount,
        hiddenRides,
        hideScoreboard,
        hideChat,
        hideHealth,
        hideNameTag,
        hideHotbar,
        hideExperienceLevel,
        onlyAutograbbing,
        displayShortName,
        showAutograbRegions,
        showQuestRadarIndicator,
        hudBackgroundOpacity,
        minimizeWindow,
        hibernationWhenRiding,
        hideLovePotionMessages,
        strategyHudRendererVersion,
        strategyHubUseTotalHours,
        trackerNormalColor,
        trackerAutograbbingColor,
        trackerRidingColor,
        trackerErrorColor,
        trackerClosestRideColor,
        closestRideMode,
        audioBoostReminderMode,
        hideCrosshairMode,
        trackerDisplayMode,
        maxGoal,
        rideGoalOverrides,
        sortingRules,
        advanceNoticeSeconds,
        showSessionStats,
        enableOpenAudioMc,
        rideReportNotifyMode,
        randomRideOverride,
        spaceMountainEnhancements,
        coasterTiltMultiplier);
  }
}
