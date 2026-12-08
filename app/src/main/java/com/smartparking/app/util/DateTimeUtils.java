package com.smartparking.app.util;

import com.smartparking.app.BuildConfig;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateTimeUtils {
    private static final DateTimeFormatter DISPLAY =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter SHORT_DISPLAY =
            DateTimeFormatter.ofPattern("dd.MM HH:mm");

    private DateTimeUtils() {
    }

    public static OffsetDateTime parseIso(String iso) {
        if (iso == null || iso.isEmpty()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(iso);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(iso)
                        .atZone(ZoneId.systemDefault())
                        .toOffsetDateTime();
            } catch (DateTimeParseException ignored) {
                return null;
            }
        }
    }

    public static String toIso(OffsetDateTime dateTime) {
        return dateTime.withOffsetSameInstant(ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    public static OffsetDateTime fromLocal(LocalDateTime local) {
        return local.atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }

    public static String formatDisplay(String iso) {
        OffsetDateTime odt = parseIso(iso);
        if (odt == null) {
            return iso == null ? "" : iso;
        }
        return odt.atZoneSameInstant(ZoneId.systemDefault()).format(DISPLAY);
    }

    public static String formatDisplay(OffsetDateTime odt) {
        if (odt == null) {
            return "";
        }
        return odt.atZoneSameInstant(ZoneId.systemDefault()).format(DISPLAY);
    }

    public static String formatShort(String iso) {
        OffsetDateTime odt = parseIso(iso);
        if (odt == null) {
            return iso == null ? "" : iso;
        }
        return odt.atZoneSameInstant(ZoneId.systemDefault()).format(SHORT_DISPLAY);
    }

    public static LocalDateTime snapToHalfHour(LocalDateTime dateTime) {
        int minute = dateTime.getMinute();
        LocalDateTime result;
        if (minute < 15) {
            result = dateTime.withMinute(0);
        } else if (minute < 45) {
            result = dateTime.withMinute(30);
        } else {
            result = dateTime.plusHours(1).withMinute(0);
        }
        return result.withSecond(0).withNano(0);
    }

    public static double hoursBetween(OffsetDateTime start, OffsetDateTime end) {
        if (start == null || end == null) {
            return 0d;
        }
        long minutes = Duration.between(start, end).toMinutes();
        return minutes / 60d;
    }

    public static double hoursBetweenIso(String startIso, String endIso) {
        return hoursBetween(parseIso(startIso), parseIso(endIso));
    }

    public static int priceForHours(double hours) {
        if (hours <= 0) {
            return 0;
        }
        return (int) Math.round(hours * BuildConfig.PRICE_PER_HOUR);
    }

    public static int bookingPrice(String startIso, String endIso) {
        return priceForHours(hoursBetweenIso(startIso, endIso));
    }

    public static String formatMoney(double value) {
        return String.format(java.util.Locale.getDefault(), "%.0f \u20BD", value);
    }
}
