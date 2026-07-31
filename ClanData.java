package com.veloriastudio.veloria.util;

import org.bukkit.ChatColor;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ColorUtil {

    // Görünen isim -> kod eşleşmesi (menü ve dokümantasyon için)
    public static final Map<String, ChatColor> RENK_KODLARI = new LinkedHashMap<>();

    static {
        RENK_KODLARI.put("&0 - Siyah", ChatColor.BLACK);
        RENK_KODLARI.put("&1 - Lacivert", ChatColor.DARK_BLUE);
        RENK_KODLARI.put("&2 - Koyu Yeşil", ChatColor.DARK_GREEN);
        RENK_KODLARI.put("&3 - Camgöbeği", ChatColor.DARK_AQUA);
        RENK_KODLARI.put("&4 - Koyu Kırmızı", ChatColor.DARK_RED);
        RENK_KODLARI.put("&5 - Mor", ChatColor.DARK_PURPLE);
        RENK_KODLARI.put("&6 - Turuncu", ChatColor.GOLD);
        RENK_KODLARI.put("&7 - Gri", ChatColor.GRAY);
        RENK_KODLARI.put("&8 - Koyu Gri", ChatColor.DARK_GRAY);
        RENK_KODLARI.put("&9 - Mavi", ChatColor.BLUE);
        RENK_KODLARI.put("&a - Yeşil", ChatColor.GREEN);
        RENK_KODLARI.put("&b - Açık Camgöbeği", ChatColor.AQUA);
        RENK_KODLARI.put("&c - Kırmızı", ChatColor.RED);
        RENK_KODLARI.put("&d - Pembe", ChatColor.LIGHT_PURPLE);
        RENK_KODLARI.put("&e - Sarı", ChatColor.YELLOW);
        RENK_KODLARI.put("&f - Beyaz", ChatColor.WHITE);
        RENK_KODLARI.put("&l - Kalın (Bold)", ChatColor.BOLD);
        RENK_KODLARI.put("&o - İtalik", ChatColor.ITALIC);
        RENK_KODLARI.put("&n - Altı Çizili", ChatColor.UNDERLINE);
        RENK_KODLARI.put("&m - Üstü Çizili", ChatColor.STRIKETHROUGH);
        RENK_KODLARI.put("&k - Şifreli (Magic)", ChatColor.MAGIC);
        RENK_KODLARI.put("&r - Sıfırla (Reset)", ChatColor.RESET);
    }

    private ColorUtil() {
    }

    public static String renklendir(String mesaj) {
        if (mesaj == null) return "";
        return ChatColor.translateAlternateColorCodes('&', mesaj);
    }

    public static boolean gecerliRenkKodu(String kod) {
        if (kod == null || kod.length() != 2 || kod.charAt(0) != '&') return false;
        return "0123456789abcdefklmnor".indexOf(Character.toLowerCase(kod.charAt(1))) != -1;
    }
}
