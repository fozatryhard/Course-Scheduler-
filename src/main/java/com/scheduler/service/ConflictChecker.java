package com.scheduler.service;

import com.scheduler.model.Course;
import com.scheduler.model.TimeSlot;

import java.util.ArrayList;
import java.util.List;

public final class ConflictChecker {
    private ConflictChecker() {
    }

    public static boolean hasConflict(Course firstCourse, Course secondCourse) {
        for (TimeSlot slotA : firstCourse.getTimeSlots()) {
            for (TimeSlot slotB : secondCourse.getTimeSlots()) {
                if (slotA.conflictsWith(slotB)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean hasConflictWithAny(Course target, List<Course> existingCourses) {
        for (Course course : existingCourses) {
            if (hasConflict(target, course)) {
                return true;
            }
        }
        return false;
    }

    public static List<String> getConflictDetails(Course firstCourse, Course secondCourse) {
        List<String> details = new ArrayList<>();
        for (TimeSlot slotA : firstCourse.getTimeSlots()) {
            for (TimeSlot slotB : secondCourse.getTimeSlots()) {
                if (slotA.conflictsWith(slotB)) {
                    details.add(firstCourse.getId() + " (" + slotA + ") xung đột với "
                            + secondCourse.getId() + " (" + slotB + ")");
                }
            }
        }
        return details;
    }
}
