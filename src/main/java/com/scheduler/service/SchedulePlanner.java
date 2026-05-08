package com.scheduler.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.scheduler.model.Course;

public class SchedulePlanner {
    private final CourseManager courseManager;

    public SchedulePlanner(CourseManager courseManager) {
        this.courseManager = courseManager;
    }

    public List<List<Course>> generatePlan(int maxCreditsPerSemester, Set<String> completedCourses) {
        if (maxCreditsPerSemester <= 0) {
            throw new IllegalArgumentException("Số tín chỉ tối đa phải lớn hơn 0.");
        }

        List<String> cycle = courseManager.getGraph().findCyclePath();
        if (!cycle.isEmpty()) {
            throw new IllegalStateException("Graph prerequisite có vòng lặp: " + String.join(" -> ", cycle));
        }

        Map<String, Course> allCourses = new HashMap<>();
        for (Course course : courseManager.getAllCourses()) {
            allCourses.put(course.getId(), course);
        }

        Set<String> completed = new LinkedHashSet<>(completedCourses);
        Set<String> remaining = new LinkedHashSet<>(allCourses.keySet());
        remaining.removeAll(completed);

        List<List<Course>> plan = new ArrayList<>();

        while (!remaining.isEmpty()) {
            List<Course> available = new ArrayList<>();
            for (String id : remaining) {
                Course course = allCourses.get(id);
                if (completed.containsAll(course.getPrerequisites())) {
                    available.add(course);
                }
            }

            if (available.isEmpty()) {
                throw new IllegalStateException("Không tìm được môn hợp lệ để xếp.");
            }

            available.sort(Comparator
                    .comparingInt((Course c) -> countUnlockedCourses(c, allCourses, remaining)).reversed()
                    .thenComparingInt(Course::getCredits).reversed()
                    .thenComparingInt((Course c) -> c.getPrerequisites().size())
                    .thenComparing(Course::getId));

            List<Course> semester = new ArrayList<>();
            int currentCredits = 0;

            for (Course candidate : available) {
                if (currentCredits > 0 && currentCredits + candidate.getCredits() > maxCreditsPerSemester) {
                    continue;
                }
                if (ConflictChecker.hasConflictWithAny(candidate, semester)) {
                    continue;
                }
                semester.add(candidate);
                currentCredits += candidate.getCredits();
            }

            if (semester.isEmpty()) {
                Course fallback = available.stream()
                        .min(Comparator.comparingInt(Course::getCredits).thenComparing(Course::getId))
                        .orElseThrow(() -> new IllegalStateException("No available course found"));
                semester.add(fallback);
            }

            semester.sort(Comparator.comparing(Course::getId));
            plan.add(semester);
            for (Course course : semester) {
                completed.add(course.getId());
                remaining.remove(course.getId());
            }
        }

        return plan;
    }

    private int countUnlockedCourses(Course candidate, Map<String, Course> allCourses, Set<String> remaining) {
        int count = 0;
        for (String id : remaining) {
            Course course = allCourses.get(id);
            if (course.getPrerequisites().contains(candidate.getId())) {
                count++;
            }
        }
        return count;
    }
}
