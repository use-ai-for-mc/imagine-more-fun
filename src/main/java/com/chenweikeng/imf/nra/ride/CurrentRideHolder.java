package com.chenweikeng.imf.nra.ride;

/**
 * Holds the currently ridden ride from server status events, with a scoreboard fallback. Null when
 * the player is not riding.
 */
public class CurrentRideHolder {
  private static RideName currentRide = null;
  private static Integer currentProgressPercent = null;
  private static Integer elapsedSeconds = null;

  public static RideName getCurrentRide() {
    return currentRide;
  }

  public static void setCurrentRide(RideName ride) {
    currentRide = ride;
    if (ride == null) {
      currentProgressPercent = null;
      elapsedSeconds = null;
    }
  }

  public static Integer getCurrentProgressPercent() {
    return currentProgressPercent;
  }

  public static void setCurrentProgressPercent(Integer percent) {
    currentProgressPercent = percent;
  }

  public static Integer getElapsedSeconds() {
    return elapsedSeconds;
  }

  public static void setElapsedSeconds(Integer seconds) {
    elapsedSeconds = seconds;
  }

  public static Integer remainingSeconds() {
    return remainingSeconds(currentRide, elapsedSeconds);
  }

  public static Integer remainingSeconds(RideName ride, Integer elapsed) {
    if (ride == null || elapsed == null || !ride.hasKnownRideTime()) {
      return null;
    }
    return Math.max(0, ride.getRideTime() - elapsed);
  }
}
