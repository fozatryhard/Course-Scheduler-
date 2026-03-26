package com.scheduler.service;

import com.scheduler.model.Course;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CourseManager {
    private final Map<String, Course> courses = new HashMap<>();
    private final CourseGraph graph = new CourseGraph();
    private Set<String> completedCourses = new LinkedHashSet<>();

    public boolean addCourse(Course course) {
        if (courses.containsKey(course.getId())) {
            return false;
        }
        courses.put(course.getId(), course);
        graph.addCourse(course.getId());
        return true;
    }

    public boolean removeCourse(String courseId) {
        Course removed = courses.remove(courseId);
        if (removed == null) {
            return false;
        }

        graph.removeCourse(courseId);
        completedCourses.remove(courseId);
        for (Course course : courses.values()) {
            course.getPrerequisites().remove(courseId);
        }
        return true;
    }

    public void addPrerequisite(String courseId, String prerequisiteId) {
        Course course = courses.get(courseId);
        Course prerequisite = courses.get(prerequisiteId);

        if (course == null || prerequisite == null) {
            throw new IllegalArgumentException("Một trong hai môn học không tồn tại.");
        }
        if (courseId.equals(prerequisiteId)) {
            throw new IllegalArgumentException("Môn học không thể là tiên quyết của chính nó.");
        }

        course.getPrerequisites().add(prerequisiteId);
        graph.addPrerequisite(courseId, prerequisiteId);
    }

    public Course getCourseById(String id) {
        return courses.get(id);
    }

    public List<Course> getAllCoursesSortedById() {
        List<Course> list = new ArrayList<>(courses.values());
        list.sort(Comparator.comparing(Course::getId));
        return list;
    }

    public List<Course> search(String keyword) {
        String lower = keyword.toLowerCase();
        List<Course> result = new ArrayList<>();

        for (Course course : courses.values()) {
            if (course.getId().toLowerCase().contains(lower)
                    || course.getName().toLowerCase().contains(lower)) {
                result.add(course);
            }
        }
        result.sort(Comparator.comparing(Course::getId));
        return result;
    }

    public Collection<Course> getAllCourses() {
        return courses.values();
    }

    public CourseGraph getGraph() {
        return graph;
    }

    public Set<String> getCompletedCourses() {
        return new LinkedHashSet<>(completedCourses);
    }

    public void setCompletedCourses(Set<String> completedCourses) {
        this.completedCourses = new LinkedHashSet<>(completedCourses);
    }

    public int getTotalCredits() {
        return courses.values().stream().mapToInt(Course::getCredits).sum();
    }
}
