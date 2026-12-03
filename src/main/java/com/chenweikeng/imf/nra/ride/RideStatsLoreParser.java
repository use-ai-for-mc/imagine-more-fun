package com.chenweikeng.imf.nra.ride;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses ride counts from ImagineFun's {@code /ridestats} container item lore. */
public final class RideStatsLoreParser {
  // ImagineFun formats counts >= 1,000 with thousands separators (e.g. "Total Rides: 1,078").
  // Reject partial/malformed comma groups via negative lookahead so "1,2" never parses as "1".
  private static final Pattern TOTAL_RIDES_PATTERN =
      Pattern.compile("Total rides:\\s*(\\d+(?:,\\d{3})*)(?!\\d|,)", Pattern.CASE_INSENSITIVE);

  private RideStatsLoreParser() {}

  /**
   * Extracts the integer count from a lore line like {@code "Total Rides: 1,078"} or {@code "Total
   * Rides: 882"}, or returns {@code null} if the line does not contain a valid count.
   */
  public static Integer parseTotalRides(String line) {
    if (line == null) {
      return null;
    }
    Matcher matcher = TOTAL_RIDES_PATTERN.matcher(line);
    if (!matcher.find()) {
      return null;
    }
    String digits = matcher.group(1).replace(",", "");
    try {
      int count = Integer.parseInt(digits);
      return count >= 0 ? count : null;
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
