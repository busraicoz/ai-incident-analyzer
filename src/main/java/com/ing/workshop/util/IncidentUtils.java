package com.ing.workshop.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public final class IncidentUtils {

    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    private IncidentUtils() {
    }

    public static String formatTimestamp(Date date) {
        return new SimpleDateFormat(DATE_FORMAT).format(date);
    }

    public static String formatIncidents(List<String> analyses) {
        return analyses.stream()
                .map(String::trim)
                .collect(Collectors.joining(",\n    ", "    ", ""));
    }

    public static String formatGroups(List<List<Integer>> groups) {
        if (groups.isEmpty()) return "[]";
        return groups.stream()
                .map(List::toString)
                .collect(Collectors.joining(", ", "[", "]"));
    }

    public static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}

