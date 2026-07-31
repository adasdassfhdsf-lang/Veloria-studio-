package com.veloriastudio.veloria.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Normal harfleri "small caps" (küçük büyük harf) unicode karakterlerine çevirir.
 * VELORIA STUDIO - oto small caps sistemi.
 */
public final class SmallCaps {

    private static final Map<Character, Character> MAP = new HashMap<>();

    static {
        put('a', 'ᴀ'); put('b', 'ʙ'); put('c', 'ᴄ'); put('d', 'ᴅ');
        put('e', 'ᴇ'); put('f', 'ꜰ'); put('g', 'ɢ'); put('h', 'ʜ');
        put('i', 'ɪ'); put('j', 'ᴊ'); put('k', 'ᴋ'); put('l', 'ʟ');
        put('m', 'ᴍ'); put('n', 'ɴ'); put('o', 'ᴏ'); put('p', 'ᴘ');
        put('q', 'ǫ'); put('r', 'ʀ'); put('s', 's'); put('t', 'ᴛ');
        put('u', 'ᴜ'); put('v', 'ᴠ'); put('w', 'ᴡ'); put('x', 'x');
        put('y', 'ʏ'); put('z', 'ᴢ');
    }

    private static void put(char normal, char small) {
        MAP.put(normal, small);
        MAP.put(Character.toUpperCase(normal), small);
    }

    private SmallCaps() {
    }

    /**
     * Verilen metni small caps karakterlere çevirir.
     * Renk kodlari (& ile baslayanlar) ve rakam/noktalama korunur.
     */
    public static String convert(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            // Renk kodlarını atlama: & veya § ile başlayan kod çiftini bozma
            if ((c == '&' || c == '\u00A7') && i + 1 < input.length()) {
                sb.append(c);
                sb.append(input.charAt(i + 1));
                i++;
                continue;
            }
            Character mapped = MAP.get(c);
            sb.append(mapped != null ? mapped : c);
        }
        return sb.toString();
    }
}
