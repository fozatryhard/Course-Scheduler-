package com.scheduler.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TimeSlot {
    private static final Set<String> VALID_DAYS = new LinkedHashSet<>(
            Arrays.asList("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
    );

    private final String dayOfWeek;
    private final int startHour;
    private final int endHour;

    public TimeSlot(String dayOfWeek, int startHour, int endHour) {
        String normalizedDay = normalizeDay(dayOfWeek);
        validate(normalizedDay, startHour, endHour);
        this.dayOfWeek = normalizedDay;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public boolean conflictsWith(TimeSlot other) {
        if (!this.dayOfWeek.equals(other.dayOfWeek)) {
            return false;
        }
        return this.startHour < other.endHour && other.startHour < this.endHour;
    }

    public static List<TimeSlot> parseList(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập lịch học. Ví dụ: MON 9-11, WED 9-10");
        }

        List<TimeSlot> slots = new ArrayList<>();
        String[] parts = raw.split(",");
        for (String part : parts) {
            String item = part.trim();
            if (item.isEmpty()) {
                continue;
            }

            String[] chunks = item.split("\\s+");
            if (chunks.length != 2) {
                throw new IllegalArgumentException("Định dạng lịch không hợp lệ: " + item);
            }

            String day = normalizeDay(chunks[0]);
            String[] hours = chunks[1].split("-");
            if (hours.length != 2) {
                throw new IllegalArgumentException("Khung giờ không hợp lệ: " + item);
            }

            int start;
            int end;
            try {
                start = Integer.parseInt(hours[0]);
                end = Integer.parseInt(hours[1]);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Giờ học phải là số nguyên: " + item);
            }

            slots.add(new TimeSlot(day, start, end));
        }

        if (slots.isEmpty()) {
            throw new IllegalArgumentException("Không tìm thấy ca học hợp lệ.");
        }
        return slots;
    }

    private static String normalizeDay(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private static void validate(String dayOfWeek, int startHour, int endHour) {
        if (!VALID_DAYS.contains(dayOfWeek)) {
            throw new IllegalArgumentException("Ngày học không hợp lệ: " + dayOfWeek);
        }
        if (startHour < 0 || startHour > 23 || endHour < 1 || endHour > 24 || startHour >= endHour) {
            throw new IllegalArgumentException("Khung giờ không hợp lệ: " + startHour + "-" + endHour);
        }
    }

    @Override
    public String toString() {
        return dayOfWeek + " " + startHour + ":00-" + endHour + ":00";
    }
}
