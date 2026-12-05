package ru.javaroot.elo.plat.txt;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Txt {
    private static final Pattern AMP_HEX = Pattern.compile("&#([0-9A-Fa-f]{6})");
    private static final Pattern BARE_HEX = Pattern.compile("&([0-9A-Fa-f]{6})");
    private static final LegacyComponentSerializer AMP_SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();
    private static final LegacyComponentSerializer SECTION_SERIALIZER = LegacyComponentSerializer.legacySection();

    private Txt() {
    }

    public static String normalizeHex(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        Matcher m1 = AMP_HEX.matcher(raw);
        StringBuilder sb = new StringBuilder(raw.length());
        while (m1.find()) {
            m1.appendReplacement(sb, "&#" + m1.group(1));
        }
        m1.appendTail(sb);

        Matcher m2 = BARE_HEX.matcher(sb.toString());
        StringBuilder out = new StringBuilder(sb.length());
        while (m2.find()) {
            m2.appendReplacement(out, "&#" + m2.group(1));
        }
        m2.appendTail(out);
        return out.toString();
    }

    public static Sub text(String key, Object val) {
        return new Sub(key, String.valueOf(val), false);
    }

    public static Sub color(String key, String val) {
        return new Sub(key, val == null ? "" : val, true);
    }

    public static Component parse(String raw, Sub... subs) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        Component comp = AMP_SERIALIZER.deserialize(normalizeHex(raw));
        if (subs != null) {
            for (Sub s : subs) {
                Component replacement = s.colored()
                        ? AMP_SERIALIZER.deserialize(normalizeHex(s.val()))
                        : Component.text(s.val());
                comp = comp.replaceText(TextReplacementConfig.builder()
                        .matchLiteral(s.key())
                        .replacement(replacement)
                        .build());
            }
        }
        return comp;
    }

    public static void send(CommandSender snd, String raw, Sub... subs) {
        if (raw == null || raw.isEmpty()) {
            return;
        }
        snd.sendMessage(parse(raw, subs));
    }

    public static String toLegacy(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        return SECTION_SERIALIZER.serialize(parse(raw));
    }

    public record Sub(String key, String val, boolean colored) {
    }
}
