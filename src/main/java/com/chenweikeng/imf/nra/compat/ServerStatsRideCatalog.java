package com.chenweikeng.imf.nra.compat;

import com.chenweikeng.imf.nra.NotRidingAlertClient;
import com.chenweikeng.imf.nra.ride.RideName;
import java.lang.reflect.Method;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Reads the active ride catalog from ImagineFunUtils's {@code ServerStats} snapshot when available.
 *
 * <p>Uses reflection so IMF stays compatible with older ImagineFunUtils builds that predate {@code
 * net.imaginefun.stats.ServerStats}.
 */
final class ServerStatsRideCatalog {
  private static final String SERVER_STATS_CLASS = "net.imaginefun.stats.ServerStats";
  private static final String RIDES_CATEGORY_ID = "rides";
  private static final String RIDE_STAT_PREFIX = "rides/";

  private boolean resolved;
  private boolean unavailable;
  private Method hasSnapshotMethod;
  private Method categoriesMethod;
  private Method statsInMethod;
  private Method categoryIdMethod;
  private Method statIdMethod;
  private Object lastSeenCategories;

  /**
   * Polls {@code ServerStats} for changes. Returns a fresh set of recognized active rides when the
   * server snapshot changed (or an empty set when cleared), or {@code null} if unchanged or
   * unsupported.
   */
  Set<RideName> pollUpdatedRides() {
    if (!ensureResolved()) {
      return null;
    }
    try {
      boolean hasSnapshot = Boolean.TRUE.equals(hasSnapshotMethod.invoke(null));
      if (!hasSnapshot) {
        if (lastSeenCategories != null) {
          lastSeenCategories = null;
          return Set.of();
        }
        return null;
      }

      List<?> categories = (List<?>) categoriesMethod.invoke(null);
      if (categories == null || categories == lastSeenCategories) {
        return null;
      }
      lastSeenCategories = categories;

      Object ridesCategory = null;
      for (Object category : categories) {
        if (category != null && RIDES_CATEGORY_ID.equals(categoryIdMethod.invoke(category))) {
          ridesCategory = category;
          break;
        }
      }
      if (ridesCategory == null) {
        return Set.of();
      }

      List<?> stats = (List<?>) statsInMethod.invoke(null, ridesCategory);
      EnumSet<RideName> activeRides = EnumSet.noneOf(RideName.class);
      if (stats != null) {
        for (Object stat : stats) {
          if (stat == null) {
            continue;
          }
          String statId = (String) statIdMethod.invoke(stat);
          if (statId == null || !statId.startsWith(RIDE_STAT_PREFIX)) {
            continue;
          }
          String apiId = statId.substring(RIDE_STAT_PREFIX.length());
          if ("overall".equalsIgnoreCase(apiId)) {
            continue;
          }
          RideName ride = RideName.fromApiId(apiId);
          if (ride != RideName.UNKNOWN) {
            activeRides.add(ride);
          }
        }
      }
      return activeRides;
    } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
      unavailable = true;
      NotRidingAlertClient.LOGGER.warn(
          "Disabling ImagineFunUtils ServerStats ride catalog reader: {}", e.getMessage());
      return null;
    }
  }

  void reset() {
    lastSeenCategories = null;
  }

  private boolean ensureResolved() {
    if (resolved) {
      return !unavailable;
    }
    resolved = true;
    try {
      Class<?> serverStats = Class.forName(SERVER_STATS_CLASS);
      Class<?> categoryType = Class.forName(SERVER_STATS_CLASS + "$Category");
      Class<?> statType = Class.forName(SERVER_STATS_CLASS + "$Stat");
      hasSnapshotMethod = serverStats.getMethod("hasSnapshot");
      categoriesMethod = serverStats.getMethod("categories");
      statsInMethod = serverStats.getMethod("statsIn", categoryType);
      categoryIdMethod = categoryType.getMethod("id");
      statIdMethod = statType.getMethod("id");
      return true;
    } catch (ReflectiveOperationException | LinkageError e) {
      unavailable = true;
      NotRidingAlertClient.LOGGER.info(
          "ImagineFunUtils ServerStats ride catalog not present; using API/calendar fallback");
      return false;
    }
  }
}
