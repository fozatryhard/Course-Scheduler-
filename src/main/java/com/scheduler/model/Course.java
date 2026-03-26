package com.scheduler.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Course {
    private final String id;
    private final String name;
    private final int credits;
    private final List<TimeSlot> timeSlots;
    private final Set<String> prerequisites;

    public Course(String id, String name, int credits, List<TimeSlot> timeSlots) {
        this.id = id;
        this.name = name;
        this.credits = credits;
        this.timeSlots = new ArrayList<>(timeSlots);
        this.prerequisites = new LinkedHashSet<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCredits() {
        return credits;
    }

    public List<TimeSlot> getTimeSlots() {
        return new ArrayList<>(timeSlots);
    }

    public Set<String> getPrerequisites() {
        return prerequisites;
    }

    public String getTimeSlotsText() {
        return timeSlots.stream().map(TimeSlot::toString).collect(Collectors.joining(", "));
    }

    public String getPrerequisitesText() {
        if (prerequisites.isEmpty()) {
            return "None";
        }
        return String.join(", ", prerequisites);
    }

    public String toDisplayString() {
        return id + " | " + name + " | " + credits + " credits | " + getTimeSlotsText();
    }
}
