package org.moboxmc.MoBoxGame.Menu.Integration;

import org.moboxmc.MoBoxGame.Lib.Message.ColorCode;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 仅通过稳定 String/Material API 处理 1.8.8 与新版服务端差异。
 */
public final class VersionAdapter {
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([0-9A-Fa-f]{6})");
    private static final boolean MODERN = classExists("org.bukkit.NamespacedKey");

    private VersionAdapter() {
    }

    public static boolean isModern() {
        return MODERN;
    }

    public static String color(String text) {
        if (text == null) {
            return null;
        }
        String converted = MODERN ? convertHex(text) : stripHex(text);
        return ColorCode.translate(converted);
    }

    public static String inventoryTitle(String text) {
        String colored = color(text);
        if (colored == null) {
            return "";
        }
        if (MODERN) {
            return colored;
        }
        if (colored.length() <= 32) {
            return colored;
        }
        int end = 32;
        if (end > 0 && colored.charAt(end - 1) == '\u00A7') {
            end--;
        }
        return colored.substring(0, end);
    }

    private static String convertHex(String text) {
        Matcher matcher = HEX_PATTERN.matcher(text);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("\u00A7x");
            for (int i = 0; i < hex.length(); i++) {
                replacement.append('\u00A7').append(hex.charAt(i));
            }
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(replacement.toString()));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static String stripHex(String text) {
        return HEX_PATTERN.matcher(text).replaceAll("\u00A7f");
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
