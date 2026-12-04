package com.chenweikeng.imf.nra.ride;

import java.time.LocalDate;
import java.util.Set;

/**
 * Resolves seasonal and active rides using server API/stats data first, falling back to local
 * calendar windows when server availability data is absent.
 */
public final class SeasonalRideSchedule {
  static final LocalDate JINGLES_EXPRESS_START = LocalDate.of(2026, 12, 1);
  static final LocalDate JINGLES_EXPRESS_END = LocalDate.of(2027, 1, 1);

  private SeasonalRideSchedule() {}

  /** Local calendar fallback for seasonal replacement pairs. */
  public static RideName forDate(RideName ride, LocalDate date) {
    if (ride == RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT
        || ride == RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK) {
      return date.getMonthValue() == 10
          ? RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK
          : RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT;
    }
    if (ride == RideName.HAUNTED_MANSION || ride == RideName.HAUNTED_MANSION_HOLIDAY) {
      boolean holiday =
          date.getMonthValue() >= 10 || (date.getMonthValue() == 1 && date.getDayOfMonth() <= 15);
      return holiday ? RideName.HAUNTED_MANSION_HOLIDAY : RideName.HAUNTED_MANSION;
    }
    return ride;
  }

  /**
   * Resolves a ride to its currently active variant, preferring live server availability signals
   * and falling back to {@link #forDate(RideName, LocalDate)}.
   */
  public static RideName resolve(
      RideName ride, LocalDate date, ServerRideAvailability availability) {
    if (ride == null) {
      return null;
    }
    if (availability != null) {
      if (ride == RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT
          || ride == RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK) {
        RideName serverChoice =
            availability.resolvePairFromServer(
                RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT,
                RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK);
        if (serverChoice != null) {
          return serverChoice;
        }
      } else if (ride == RideName.HAUNTED_MANSION || ride == RideName.HAUNTED_MANSION_HOLIDAY) {
        RideName serverChoice =
            availability.resolvePairFromServer(
                RideName.HAUNTED_MANSION, RideName.HAUNTED_MANSION_HOLIDAY);
        if (serverChoice != null) {
          return serverChoice;
        }
      } else if (ride == RideName.SPACE_MOUNTAIN || ride == RideName.HYPERSPACE_MOUNTAIN) {
        RideName serverChoice =
            availability.resolvePairFromServer(
                RideName.SPACE_MOUNTAIN, RideName.HYPERSPACE_MOUNTAIN);
        if (serverChoice != null) {
          return serverChoice;
        }
      }
    }
    return forDate(ride, date);
  }

  /**
   * Returns whether {@code ride} is currently available on ImagineFun, preferring server API/stats
   * observations and falling back to local calendar rules when server signals are unavailable.
   */
  public static boolean isAvailable(
      RideName ride, LocalDate date, ServerRideAvailability availability) {
    if (ride == null || ride == RideName.UNKNOWN) {
      return false;
    }
    if (ride == RideName.THE_JINGLES_EXPRESS) {
      if (availability != null && availability.isPositivelyObserved(ride)) {
        return true;
      }
      return !date.isBefore(JINGLES_EXPRESS_START) && !date.isAfter(JINGLES_EXPRESS_END);
    }
    if (isReplacementPairMember(ride)) {
      return resolve(ride, date, availability) == ride;
    }
    if (availability != null && availability.hasServerStatsCatalog()) {
      return availability.isPositivelyObserved(ride);
    }
    return true;
  }

  /** Either enabled version keeps a facility in the plan; hiding both excludes it. */
  public static boolean isHidden(RideName ride, Set<String> hidden) {
    return isHidden(ride, hidden, null);
  }

  /**
   * Visibility check matching {@link #isHidden(RideName, Set)} and also inheriting Space Mountain's
   * visibility when the server reports Hyperspace Mountain as the active overlay.
   */
  public static boolean isHidden(
      RideName ride, Set<String> hidden, ServerRideAvailability availability) {
    if (hidden == null) return false;
    if (ride == RideName.HAUNTED_MANSION || ride == RideName.HAUNTED_MANSION_HOLIDAY) {
      return hidden.contains(RideName.HAUNTED_MANSION.toMatchString())
          && hidden.contains(RideName.HAUNTED_MANSION_HOLIDAY.toMatchString());
    }
    if (ride == RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT
        || ride == RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK) {
      return hidden.contains(RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT.toMatchString())
          && hidden.contains(RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK.toMatchString());
    }
    if ((ride == RideName.SPACE_MOUNTAIN || ride == RideName.HYPERSPACE_MOUNTAIN)
        && availability != null
        && availability.resolvePairFromServer(RideName.SPACE_MOUNTAIN, RideName.HYPERSPACE_MOUNTAIN)
            == RideName.HYPERSPACE_MOUNTAIN) {
      return hidden.contains(RideName.SPACE_MOUNTAIN.toMatchString())
          && hidden.contains(RideName.HYPERSPACE_MOUNTAIN.toMatchString());
    }
    return hidden.contains(ride.toMatchString());
  }

  private static boolean isReplacementPairMember(RideName ride) {
    return ride == RideName.HAUNTED_MANSION
        || ride == RideName.HAUNTED_MANSION_HOLIDAY
        || ride == RideName.GUARDIANS_OF_THE_GALAXY_MISSION_BREAKOUT
        || ride == RideName.GUARDIANS_OF_THE_GALAXY_MONSTERS_AFTER_DARK
        || ride == RideName.SPACE_MOUNTAIN
        || ride == RideName.HYPERSPACE_MOUNTAIN;
  }
}
