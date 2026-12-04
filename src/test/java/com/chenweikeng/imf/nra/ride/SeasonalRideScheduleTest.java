package com.chenweikeng.imf.nra.ride;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SeasonalRideScheduleTest {
  @Test
  void guardiansChangesAtOctoberBoundariesEveryYear() {
    for (int year : new int[] {2026, 2027}) {
      assertEquals(RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT, guardians(year, 9, 30));
      assertEquals(RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK, guardians(year, 10, 1));
      assertEquals(RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK, guardians(year, 10, 31));
      assertEquals(RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT, guardians(year, 11, 1));
    }
  }

  private RideName guardians(int year, int month, int day) {
    return SeasonalRideSchedule.forDate(
        RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK, LocalDate.of(year, month, day));
  }

  @Test
  void mansionIncludesJanuary15AndReturnsToOrdinaryOnJanuary16() {
    assertEquals(RideName.HAUNTED_MANSION, mansion(2026, 9, 30));
    assertEquals(RideName.HAUNTED_MANSION_HOLIDAY, mansion(2026, 10, 1));
    assertEquals(RideName.HAUNTED_MANSION_HOLIDAY, mansion(2026, 12, 31));
    assertEquals(RideName.HAUNTED_MANSION_HOLIDAY, mansion(2027, 1, 1));
    assertEquals(RideName.HAUNTED_MANSION_HOLIDAY, mansion(2027, 1, 15));
    assertEquals(RideName.HAUNTED_MANSION, mansion(2027, 1, 16));
    assertEquals(
        RideName.HYPERSPACE_MOUNTAIN,
        SeasonalRideSchedule.forDate(RideName.HYPERSPACE_MOUNTAIN, LocalDate.of(2026, 10, 1)));
  }

  private RideName mansion(int year, int month, int day) {
    return SeasonalRideSchedule.forDate(RideName.HAUNTED_MANSION, LocalDate.of(year, month, day));
  }

  @Test
  void defaultAndPreviouslySwitchedVisibilityAllowFamilyButHidingBothExcludesIt() {
    assertFalse(
        SeasonalRideSchedule.isHidden(
            RideName.HAUNTED_MANSION_HOLIDAY, Set.of("Haunted Mansion Holiday")));
    assertFalse(SeasonalRideSchedule.isHidden(RideName.HAUNTED_MANSION, Set.of("Haunted Mansion")));
    assertTrue(
        SeasonalRideSchedule.isHidden(
            RideName.HAUNTED_MANSION_HOLIDAY,
            Set.of("Haunted Mansion", "Haunted Mansion Holiday")));
  }

  @Test
  void jinglesExpressLocalFallbackRunsThroughJanuary1_2027() {
    ServerRideAvailability empty = new ServerRideAvailability();
    assertFalse(
        SeasonalRideSchedule.isAvailable(
            RideName.THE_JINGLES_EXPRESS, LocalDate.of(2026, 11, 30), empty));
    assertTrue(
        SeasonalRideSchedule.isAvailable(
            RideName.THE_JINGLES_EXPRESS, LocalDate.of(2026, 12, 1), empty));
    assertTrue(
        SeasonalRideSchedule.isAvailable(
            RideName.THE_JINGLES_EXPRESS, LocalDate.of(2026, 12, 4), empty));
    assertTrue(
        SeasonalRideSchedule.isAvailable(
            RideName.THE_JINGLES_EXPRESS, LocalDate.of(2027, 1, 1), empty));
    assertFalse(
        SeasonalRideSchedule.isAvailable(
            RideName.THE_JINGLES_EXPRESS, LocalDate.of(2027, 1, 2), empty));
    assertFalse(
        SeasonalRideSchedule.isAvailable(
            RideName.THE_JINGLES_EXPRESS, LocalDate.of(2027, 12, 15), empty));
  }

  @Test
  void jinglesExpressServerSignalsOverrideExpiredLocalFallback() {
    LocalDate afterFallback = LocalDate.of(2027, 1, 10);

    ServerRideAvailability byWeekly = new ServerRideAvailability();
    byWeekly.updateWeeklyActiveRides(Set.of(RideName.THE_JINGLES_EXPRESS));
    assertTrue(
        SeasonalRideSchedule.isAvailable(RideName.THE_JINGLES_EXPRESS, afterFallback, byWeekly));

    ServerRideAvailability byLive = new ServerRideAvailability();
    byLive.recordLiveRide(RideName.THE_JINGLES_EXPRESS);
    assertTrue(
        SeasonalRideSchedule.isAvailable(RideName.THE_JINGLES_EXPRESS, afterFallback, byLive));

    ServerRideAvailability byStats = new ServerRideAvailability();
    byStats.updateServerStatsRides(Set.of(RideName.THE_JINGLES_EXPRESS));
    assertTrue(
        SeasonalRideSchedule.isAvailable(RideName.THE_JINGLES_EXPRESS, afterFallback, byStats));
  }

  @Test
  void serverStatsOverridesLocalCalendarForReplacementPairsAndHyperspace() {
    ServerRideAvailability availability = new ServerRideAvailability();
    availability.updateServerStatsRides(
        List.of(
            RideName.ALICE_IN_WONDERLAND,
            RideName.ASTRO_ORBITOR,
            RideName.AUTOPIA,
            RideName.BIG_THUNDER_MOUNTAIN_RAILROAD,
            RideName.BUZZ_LIGHTYEAR_ASTRO_BLASTERS,
            RideName.CASEY_JR_CIRCUS_TRAIN,
            RideName.DUMBO_THE_FLYING_ELEPHANT,
            RideName.TIANAS_BAYOU_ADVENTURE,
            RideName.HAUNTED_MANSION_HOLIDAY,
            RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK,
            RideName.HYPERSPACE_MOUNTAIN));

    // Even in May (outside local Oct/Nov/Dec windows), ServerStats dictates the active variants.
    LocalDate may = LocalDate.of(2027, 5, 4);
    assertEquals(
        RideName.HAUNTED_MANSION_HOLIDAY,
        SeasonalRideSchedule.resolve(RideName.HAUNTED_MANSION, may, availability));
    assertEquals(
        RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK,
        SeasonalRideSchedule.resolve(
            RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT, may, availability));
    assertEquals(
        RideName.HYPERSPACE_MOUNTAIN,
        SeasonalRideSchedule.resolve(RideName.SPACE_MOUNTAIN, may, availability));
    assertTrue(SeasonalRideSchedule.isAvailable(RideName.HYPERSPACE_MOUNTAIN, may, availability));
    assertFalse(SeasonalRideSchedule.isAvailable(RideName.SPACE_MOUNTAIN, may, availability));

    // Hyperspace Mountain inherits Space Mountain's visibility while server-confirmed active.
    assertFalse(
        SeasonalRideSchedule.isHidden(
            RideName.HYPERSPACE_MOUNTAIN, Set.of("Hyperspace Mountain"), availability));
    assertTrue(
        SeasonalRideSchedule.isHidden(
            RideName.HYPERSPACE_MOUNTAIN,
            Set.of("Space Mountain", "Hyperspace Mountain"),
            availability));

    // Retired/absent non-seasonal rides are filtered when ServerStats catalog is present,
    // while active rides in the catalog remain available.
    assertTrue(
        SeasonalRideSchedule.isAvailable(RideName.TIANAS_BAYOU_ADVENTURE, may, availability));
    assertFalse(SeasonalRideSchedule.isAvailable(RideName.SPLASH_MOUNTAIN, may, availability));
  }

  @Test
  void liveRideAndWeeklySignalsActAsSecondaryServerSourcesBeforeCalendarFallback() {
    LocalDate june = LocalDate.of(2027, 6, 15);
    ServerRideAvailability availability = new ServerRideAvailability();
    availability.updateWeeklyActiveRides(Set.of(RideName.HAUNTED_MANSION_HOLIDAY));
    assertEquals(
        RideName.HAUNTED_MANSION_HOLIDAY,
        SeasonalRideSchedule.resolve(RideName.HAUNTED_MANSION, june, availability));

    // A live ride on Haunted Mansion supersedes an older weekly-only HMH signal.
    availability.recordLiveRide(RideName.HAUNTED_MANSION);
    assertEquals(
        RideName.HAUNTED_MANSION,
        SeasonalRideSchedule.resolve(RideName.HAUNTED_MANSION, june, availability));

    // Without ServerStats catalog, permanent rides still fall back to available.
    assertTrue(SeasonalRideSchedule.isAvailable(RideName.SPLASH_MOUNTAIN, june, availability));
  }
}
