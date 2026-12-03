package com.chenweikeng.imf.nra.ride;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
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
}
