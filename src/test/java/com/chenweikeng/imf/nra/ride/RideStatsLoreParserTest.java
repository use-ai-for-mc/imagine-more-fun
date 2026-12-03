package com.chenweikeng.imf.nra.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class RideStatsLoreParserTest {
  @Test
  void parsesPlainAndCommaFormattedCounts() {
    assertEquals(0, RideStatsLoreParser.parseTotalRides("Total Rides: 0"));
    assertEquals(21, RideStatsLoreParser.parseTotalRides("Total Rides: 21"));
    assertEquals(882, RideStatsLoreParser.parseTotalRides("Total Rides: 882"));
    assertEquals(1078, RideStatsLoreParser.parseTotalRides("Total Rides: 1,078"));
    assertEquals(1397, RideStatsLoreParser.parseTotalRides("Total rides: 1,397"));
    assertEquals(54307, RideStatsLoreParser.parseTotalRides("Total Rides: 54,307"));
    assertEquals(1234567, RideStatsLoreParser.parseTotalRides("Total Rides: 1,234,567"));
    assertEquals(1078, RideStatsLoreParser.parseTotalRides("Total Rides: 1078"));
  }

  @Test
  void rejectsMissingOrMalformedCounts() {
    assertNull(RideStatsLoreParser.parseTotalRides(null));
    assertNull(RideStatsLoreParser.parseTotalRides("Total Ride Time: 1d 8h 15m 58s"));
    assertNull(RideStatsLoreParser.parseTotalRides("Total Rides: 1,2"));
    assertNull(RideStatsLoreParser.parseTotalRides("Total Rides: 1,2345"));
    assertNull(RideStatsLoreParser.parseTotalRides("Total Rides: 999999999999999"));
  }
}
