package com.veloriastudio.veloria.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * "10dk", "1s", "30sn", "2g", "kalici"/"süresiz" gibi süre ifadelerini
 * milisaniyeye çevirir. VELORIA STUDIO.
 */
public final class TimeUtil {

    private static final Pattern PATTERN = Pattern.compile("(\\d+)(sn|dk|s|g)");

    private TimeUtil() {
    }

    /**
     * @return milisaniye cinsinden süre. Süresiz ise -1 döner.
     */
    public static long parse(String input) {
        if (input == null) return -1;
        String lower = input.toLowerCase().trim();
        if (lower.equals("kalici") || lower.equals("kalıcı") || lower.equals("süresiz")
                || lower.equals("suresiz") || lower.equals("permanent")) {
            return -1;
        }
        Matcher matcher = PATTERN.matcher(lower);
        long totalMs = 0;
        boolean found = false;
        while (matcher.find()) {
            found = true;
            long amount = Long.parseLong(matcher.group(1));
            String unit = matcher.group(2);
            switch (unit) {
                case "sn" -> totalMs += amount * 1000L;
                case "dk" -> totalMs += amount * 60_000L;
                case "s" -> totalMs += amount * 3_600_000L;
                case "g" -> totalMs += amount * 86_400_000L;
            }
        }
        if (!found) {
            // Sadece sayı verildiyse dakika olarak kabul et
            try {
                return Long.parseLong(lower) * 60_000L;
            } catch (NumberFormatException e) {
                return 10 * 60_000L; // varsayılan 10 dakika
            }
        }
        return totalMs;
    }

    public static String okunabilir(long ms) {
        if (ms < 0) return "Kalıcı";
        long saniye = ms / 1000;
        long gun = saniye / 86400;
        saniye %= 86400;
        long saat = saniye / 3600;
        saniye %= 3600;
        long dakika = saniye / 60;
        saniye %= 60;
        StringBuilder sb = new StringBuilder();
        if (gun > 0) sb.append(gun).append("g ");
        if (saat > 0) sb.append(saat).append("s ");
        if (dakika > 0) sb.append(dakika).append("dk ");
        if (saniye > 0 || sb.length() == 0) sb.append(saniye).append("sn");
        return sb.toString().trim();
    }
}
