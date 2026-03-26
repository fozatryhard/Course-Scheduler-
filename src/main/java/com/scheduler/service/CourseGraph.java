package com.scheduler.service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

public class CourseGraph {
    private final Map<String, Set<String>> prerequisiteMap = new HashMap<>();

    public void addCourse(String courseId) {
        prerequisiteMap.putIfAbsent(courseId, new LinkedHashSet<>());
    }

    public void addPrerequisite(String courseId, String prerequisiteId) {
        addCourse(courseId);
        addCourse(prerequisiteId);
        prerequisiteMap.get(courseId).add(prerequisiteId);
    }

    public void removeCourse(String courseId) {
        prerequisiteMap.remove(courseId);
        for (Set<String> prerequisites : prerequisiteMap.values()) {
            prerequisites.remove(courseId);
        }
    }

    public int getEdgeCount() {
        int count = 0;
        for (Set<String> prerequisites : prerequisiteMap.values()) {
            count += prerequisites.size();
        }
        return count;
    }

    public List<String> topologicalSort() {
        Map<String, Integer> indegree = new HashMap<>();
        Map<String, List<String>> reverseGraph = new HashMap<>();

        for (String course : prerequisiteMap.keySet()) {
            indegree.putIfAbsent(course, 0);
            reverseGraph.putIfAbsent(course, new ArrayList<>());
        }

        for (Map.Entry<String, Set<String>> entry : prerequisiteMap.entrySet()) {
            String course = entry.getKey();
            for (String prerequisite : entry.getValue()) {
                reverseGraph.putIfAbsent(prerequisite, new ArrayList<>());
                reverseGraph.get(prerequisite).add(course);
                indegree.put(course, indegree.getOrDefault(course, 0) + 1);
            }
        }

        Queue<String> queue = new PriorityQueue<>();
        for (Map.Entry<String, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.offer(entry.getKey());
            }
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String current = queue.poll();
            result.add(current);
            for (String next : reverseGraph.getOrDefault(current, Collections.emptyList())) {
                indegree.put(next, indegree.get(next) - 1);
                if (indegree.get(next) == 0) {
                    queue.offer(next);
                }
            }
        }

        if (result.size() != prerequisiteMap.size()) {
            throw new IllegalStateException("Graph có vòng lặp prerequisite.");
        }

        return result;
    }

    public List<String> findCyclePath() {
        Set<String> visited = new HashSet<>();
        Set<String> recursionStack = new HashSet<>();
        Deque<String> path = new ArrayDeque<>();

        for (String course : prerequisiteMap.keySet()) {
            List<String> cycle = dfsFindCycle(course, visited, recursionStack, path);
            if (!cycle.isEmpty()) {
                return cycle;
            }
        }
        return Collections.emptyList();
    }

    private List<String> dfsFindCycle(String current,
                                      Set<String> visited,
                                      Set<String> recursionStack,
                                      Deque<String> path) {
        if (recursionStack.contains(current)) {
            List<String> cycle = new ArrayList<>();
            boolean foundStart = false;
            for (String node : path) {
                if (node.equals(current)) {
                    foundStart = true;
                }
                if (foundStart) {
                    cycle.add(node);
                }
            }
            cycle.add(current);
            return cycle;
        }

        if (visited.contains(current)) {
            return Collections.emptyList();
        }

        visited.add(current);
        recursionStack.add(current);
        path.addLast(current);

        for (String prerequisite : prerequisiteMap.getOrDefault(current, Collections.emptySet())) {
            List<String> cycle = dfsFindCycle(prerequisite, visited, recursionStack, path);
            if (!cycle.isEmpty()) {
                return cycle;
            }
        }

        recursionStack.remove(current);
        path.removeLast();
        return Collections.emptyList();
    }
}
