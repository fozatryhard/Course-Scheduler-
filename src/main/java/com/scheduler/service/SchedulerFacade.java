package com.scheduler.service;

import com.scheduler.model.Course;
import com.scheduler.model.TimeSlot;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SchedulerFacade {
    private final CourseManager courseManager = new CourseManager();
    private final SchedulePlanner planner = new SchedulePlanner(courseManager);

    public SchedulerFacade() {
        SampleDataLoader.load(courseManager);
    }

    public List<Course> getAllCourses() {
        return courseManager.getAllCoursesSortedById();
    }

    public List<Course> searchCourses(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCourses();
        }
        return courseManager.search(keyword.trim());
    }

    public boolean addCourse(String id, String name, int credits, String scheduleText) {
        String normalizedId = normalizeId(id);
        if (normalizedId.isEmpty()) {
            throw new IllegalArgumentException("Mã môn học không được để trống.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên môn học không được để trống.");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("Số tín chỉ phải lớn hơn 0.");
        }
        List<TimeSlot> slots = TimeSlot.parseList(scheduleText);
        return courseManager.addCourse(new Course(normalizedId, name.trim(), credits, slots));
    }

    public boolean removeCourse(String courseId) {
        return courseManager.removeCourse(normalizeId(courseId));
    }

    public void addPrerequisite(String courseId, String prerequisiteId) {
        courseManager.addPrerequisite(normalizeId(courseId), normalizeId(prerequisiteId));
    }

    public List<String> getCyclePath() {
        return courseManager.getGraph().findCyclePath();
    }

    public List<String> getTopologicalOrder() {
        return courseManager.getGraph().topologicalSort();
    }

    public List<String> getAllPrerequisiteLines() {
        List<String> result = new ArrayList<>();
        for (Course course : getAllCourses()) {
            for (String prerequisite : course.getPrerequisites()) {
                result.add(prerequisite + " -> " + course.getId());
            }
        }
        return result;
    }

    public List<String> getConflictDetails(String courseIdA, String courseIdB) {
        Course a = courseManager.getCourseById(normalizeId(courseIdA));
        Course b = courseManager.getCourseById(normalizeId(courseIdB));
        if (a == null || b == null) {
            throw new IllegalArgumentException("Không tìm thấy một trong hai môn học.");
        }
        return ConflictChecker.getConflictDetails(a, b);
    }

    public boolean hasConflict(String courseIdA, String courseIdB) {
        Course a = courseManager.getCourseById(normalizeId(courseIdA));
        Course b = courseManager.getCourseById(normalizeId(courseIdB));
        if (a == null || b == null) {
            throw new IllegalArgumentException("Không tìm thấy một trong hai môn học.");
        }
        return ConflictChecker.hasConflict(a, b);
    }

    public List<List<Course>> generatePlan(int maxCredits, Set<String> completedCourses) {
        courseManager.setCompletedCourses(completedCourses);
        return planner.generatePlan(maxCredits, completedCourses);
    }

    public Set<String> getCompletedCourses() {
        return courseManager.getCompletedCourses();
    }

    public List<String> getCourseIds() {
        return getAllCourses().stream().map(Course::getId).collect(Collectors.toList());
    }

    public Course getCourseById(String id) {
        return courseManager.getCourseById(normalizeId(id));
    }

    public int getTotalCourseCount() {
        return courseManager.getAllCourses().size();
    }

    public int getCompletedCourseCount() {
        return courseManager.getCompletedCourses().size();
    }

    public int getPrerequisiteCount() {
        return courseManager.getGraph().getEdgeCount();
    }

    public int getTotalCredits() {
        return courseManager.getTotalCredits();
    }

    public int countConflictingPairs() {
        List<Course> courses = getAllCourses();
        int count = 0;
        for (int i = 0; i < courses.size(); i++) {
            for (int j = i + 1; j < courses.size(); j++) {
                if (ConflictChecker.hasConflict(courses.get(i), courses.get(j))) {
                    count++;
                }
            }
        }
        return count;
    }

    public Set<String> normalizeCompletedSelections(Set<String> selected) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String id : selected) {
            if (getCourseById(id) != null) {
                normalized.add(normalizeId(id));
            }
        }
        return normalized;
    }

    private String normalizeId(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }
}
