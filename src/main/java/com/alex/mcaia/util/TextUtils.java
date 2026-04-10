package com.alex.mcaia.util;

import java.util.ArrayList;
import java.util.List;

public final class TextUtils {
    private TextUtils() {
    }

    public static List<String> wrapLines(String text, int maxLineLength) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return List.of("");
        }

        String normalized = text.replace("\r\n", "\n").trim();
        for (String paragraph : normalized.split("\n")) {
            appendWrappedLine(paragraph.trim().replaceAll("\\s+", " "), maxLineLength, lines);
        }

        return lines.isEmpty() ? List.of("") : lines;
    }

    private static void appendWrappedLine(String line, int maxLineLength, List<String> lines) {
        if (line.isEmpty()) {
            return;
        }

        String remaining = line;
        while (remaining.length() > maxLineLength) {
            int splitAt = remaining.lastIndexOf(' ', maxLineLength);
            if (splitAt <= 0) {
                splitAt = maxLineLength;
            }
            lines.add(remaining.substring(0, splitAt).trim());
            remaining = remaining.substring(splitAt).trim();
        }

        if (!remaining.isEmpty()) {
            lines.add(remaining);
        }
    }
}
