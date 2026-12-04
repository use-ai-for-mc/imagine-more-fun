package com.chenweikeng.imf.nra.ride;

import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Tracks server-reported ride availability for the active ImagineFun connection.
 *
 * <p>Combines three server signals in decreasing order of authority:
 *
 * <ol>
 *   <li>The server-pushed {@code ServerStats} rides catalog (authoritative list of currently active
 *       main-park and retro attractions, including active seasonal overlays).
 *   <li>Live {@code RIDE_STATUS} packets observed during this connection.
 *   <li>Weekly ride activity ({@code weekly.count > 0}) from {@code /v1/session/rides}.
 * </ol>
 */
public final class ServerRideAvailability {
  static final int MIN_SERVER_STATS_CATALOG_SIZE = 10;

  private static final ServerRideAvailability INSTANCE = new ServerRideAvailability();

  private final EnumSet<RideName> serverStatsRides = EnumSet.noneOf(RideName.class);
  private final EnumSet<RideName> weeklyActiveRides = EnumSet.noneOf(RideName.class);
  private final Map<RideName, Long> liveObservedSequence = new EnumMap<>(RideName.class);
  private long liveSequence;

  public static ServerRideAvailability getInstance() {
    return INSTANCE;
  }

  public void updateServerStatsRides(Collection<RideName> rides) {
    serverStatsRides.clear();
    if (rides == null) {
      return;
    }
    for (RideName ride : rides) {
      if (ride != null && ride != RideName.UNKNOWN) {
        serverStatsRides.add(ride);
      }
    }
  }

  public void updateWeeklyActiveRides(Collection<RideName> rides) {
    weeklyActiveRides.clear();
    if (rides == null) {
      return;
    }
    for (RideName ride : rides) {
      if (ride != null && ride != RideName.UNKNOWN) {
        weeklyActiveRides.add(ride);
      }
    }
  }

  public void recordLiveRide(RideName ride) {
    if (ride == null || ride == RideName.UNKNOWN) {
      return;
    }
    liveObservedSequence.put(ride, ++liveSequence);
  }

  /** Whether the server has provided a complete enough {@code ServerStats} rides catalog. */
  public boolean hasServerStatsCatalog() {
    return serverStatsRides.size() >= MIN_SERVER_STATS_CATALOG_SIZE;
  }

  public boolean isInServerStats(RideName ride) {
    return ride != null && serverStatsRides.contains(ride);
  }

  public boolean hasWeeklyActivity(RideName ride) {
    return ride != null && weeklyActiveRides.contains(ride);
  }

  public boolean wasObservedLive(RideName ride) {
    return ride != null && liveObservedSequence.containsKey(ride);
  }

  public boolean isPositivelyObserved(RideName ride) {
    return isInServerStats(ride) || wasObservedLive(ride) || hasWeeklyActivity(ride);
  }

  public Set<RideName> serverStatsRides() {
    return Set.copyOf(serverStatsRides);
  }

  /**
   * Resolves an ordinary/seasonal replacement pair using server signals only. Returns {@code null}
   * when no unambiguous server signal is available so callers can fall back to the local calendar.
   */
  public RideName resolvePairFromServer(RideName primary, RideName seasonal) {
    boolean statsPrimary = isInServerStats(primary);
    boolean statsSeasonal = isInServerStats(seasonal);
    if (statsSeasonal && !statsPrimary) {
      return seasonal;
    }
    if (statsPrimary && !statsSeasonal) {
      return primary;
    }

    long primarySeq = liveObservedSequence.getOrDefault(primary, 0L);
    long seasonalSeq = liveObservedSequence.getOrDefault(seasonal, 0L);
    if (seasonalSeq > primarySeq) {
      return seasonal;
    }
    if (primarySeq > seasonalSeq) {
      return primary;
    }

    boolean weeklyPrimary = hasWeeklyActivity(primary);
    boolean weeklySeasonal = hasWeeklyActivity(seasonal);
    if (weeklySeasonal && !weeklyPrimary) {
      return seasonal;
    }
    if (weeklyPrimary && !weeklySeasonal) {
      return primary;
    }

    return null;
  }

  public void reset() {
    serverStatsRides.clear();
    weeklyActiveRides.clear();
    liveObservedSequence.clear();
    liveSequence = 0L;
  }
}
