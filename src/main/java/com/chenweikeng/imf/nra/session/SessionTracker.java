package com.chenweikeng.imf.nra.session;

import com.chenweikeng.imf.nra.ride.RideName;
import java.util.HashMap;
import java.util.Map;

public class SessionTracker {
  private static SessionTracker instance;

  private DailySessionData data;

  private SessionTracker() {}

  public static SessionTracker getInstance() {
    if (instance == null) {
      instance = new SessionTracker();
    }
    return instance;
  }

  public void onSessionStart() {
    data = DailySessionData.load();
    data.checkDateRollover();
    data.startSession();
    data.forceSave();
  }

  public void onRideCompleted(RideName ride) {
    if (data == null) {
      return;
    }
    data.checkDateRollover();
    int rideTime = ride != null && ride.hasKnownRideTime() ? ride.getRideTime() : 0;
    data.onRideCompleted(rideTime);
    MilestoneHandler.checkMilestone(data.ridesCompleted, data.totalRideTimeSeconds);
  }

  public int getRidesToday() {
    return data != null ? data.ridesCompleted : 0;
  }

  public long getRideTimeToday() {
    return data != null ? data.totalRideTimeSeconds : 0;
  }

  public long getOnlineSeconds() {
    return data != null ? data.getOnlineSeconds() : 0;
  }

  public int getCurrentStreak() {
    return data != null ? data.currentStreak : 0;
  }

  public int getPinHoarderTrades() {
    return data != null ? data.pinHoarderTrades : 0;
  }

  public int getPinBoxesOpened() {
    return data != null ? data.pinBoxesOpened : 0;
  }

  public int getNewMintPinsAdded() {
    return data != null ? data.newMintPinsAdded : 0;
  }

  public void onPinHoarderTrade() {
    if (data != null) {
      data.checkDateRollover();
      data.onPinHoarderTrade();
    }
  }

  public void onPinBoxOpened() {
    if (data != null) {
      data.checkDateRollover();
      data.onPinBoxOpened();
    }
  }

  public void onNewMintPinAdded() {
    if (data != null) {
      data.checkDateRollover();
      data.onNewMintPinAdded();
    }
  }

  public void onFoodConsumed(String itemName) {
    if (data != null) {
      data.checkDateRollover();
      data.onFoodConsumed(itemName);
    }
  }

  public Map<String, Integer> getFoodConsumed() {
    return data != null ? data.getFoodConsumed() : new HashMap<>();
  }

  public void checkAndSaveIfNeeded() {
    if (data != null) {
      data.checkDateRollover();
      data.saveIfDirty();
    }
  }

  public void onSessionEnd() {
    if (data != null) {
      data.endSession();
      data.forceSave();
    }
  }

  public boolean isActive() {
    return data != null;
  }
}
