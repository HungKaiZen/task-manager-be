package com.hungjava.auth.util;

import java.time.ZoneId;
import java.time.zone.ZoneRulesException;

public class TimeZoneUtil {

    private TimeZoneUtil() {}

    public static ZoneId resolveZone(String zoneHeader) {
        if (zoneHeader == null || zoneHeader.isBlank()) {
            return ZoneId.of("UTC");
        }

        try {
            return ZoneId.of(zoneHeader);
        } catch (ZoneRulesException ex) {
            return ZoneId.of("UTC");
        }
    }
}
