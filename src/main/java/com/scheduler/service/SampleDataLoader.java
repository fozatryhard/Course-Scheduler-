package com.scheduler.service;

import com.scheduler.model.Course;
import com.scheduler.model.TimeSlot;

import java.util.ArrayList;
import java.util.List;

public final class SampleDataLoader {
    private static final List<String> DAYS = List.of("MON", "TUE", "WED", "THU", "FRI", "SAT");

    private SampleDataLoader() {
    }

    public static void load(CourseManager courseManager) {
        List<CourseSeed> seeds = List.of(
                new CourseSeed("CS101", "Programming Fundamentals", 3),
                new CourseSeed("MATH101", "Calculus for Computing", 3),
                new CourseSeed("ENG101", "Academic Communication", 2),
                new CourseSeed("CS103", "Computer Systems Fundamentals", 4),
                new CourseSeed("CS102", "Object-Oriented Programming", 3, "CS101"),
                new CourseSeed("MATH201", "Discrete Mathematics", 3, "MATH101"),
                new CourseSeed("STAT201", "Probability for Computing", 3, "MATH101"),
                new CourseSeed("CS202", "Computer Organization", 3, "CS103"),
                new CourseSeed("CS201", "Data Structures", 4, "CS102", "MATH201"),
                new CourseSeed("DB201", "Database Systems", 3, "CS102"),
                new CourseSeed("SE301", "Software Engineering", 3, "CS201", "DB201"),
                new CourseSeed("CS301", "Algorithm Design and Analysis", 4, "CS201", "MATH201"),
                new CourseSeed("NET301", "Computer Networks", 3, "CS202"),
                new CourseSeed("OS302", "Operating Systems", 4, "CS201", "CS202"),
                new CourseSeed("AI401", "Introduction to Artificial Intelligence", 3, "CS301", "STAT201")
        );

        for (int i = 0; i < seeds.size(); i++) {
            CourseSeed seed = seeds.get(i);
            courseManager.addCourse(new Course(seed.id(), seed.name(), seed.credits(), generateTimeSlots(seed, i)));
        }

        for (CourseSeed seed : seeds) {
            for (String prerequisite : seed.prerequisites()) {
                courseManager.addPrerequisite(seed.id(), prerequisite);
            }
        }
    }

    private static List<TimeSlot> generateTimeSlots(CourseSeed seed, int index) {
        return switch (seed.credits()) {
            case 4 -> buildFourCreditPattern(seed.id(), index);
            case 3 -> buildThreeCreditPattern(seed.id(), index);
            case 2 -> buildTwoCreditPattern(seed.id(), index);
            default -> buildSinglePattern(seed.id(), index, Math.max(1, seed.credits()));
        };
    }

    private static List<TimeSlot> buildFourCreditPattern(String courseId, int index) {
        int[][] patterns = {
                {0, 8, 10, 2, 8, 10},
                {0, 10, 12, 2, 10, 12},
                {1, 8, 10, 3, 8, 10},
                {1, 13, 15, 3, 13, 15},
                {2, 13, 15, 4, 13, 15},
                {1, 15, 17, 4, 15, 17},
                {0, 15, 17, 3, 15, 17},
                {2, 8, 10, 5, 8, 10}
        };
        int[] pattern = patterns[selectIndex(courseId, index, patterns.length)];
        return List.of(
                new TimeSlot(DAYS.get(pattern[0]), pattern[1], pattern[2]),
                new TimeSlot(DAYS.get(pattern[3]), pattern[4], pattern[5])
        );
    }

    private static List<TimeSlot> buildThreeCreditPattern(String courseId, int index) {
        int[][] patterns = {
                {0, 13, 16},
                {1, 8, 11},
                {2, 9, 12},
                {3, 13, 16},
                {4, 8, 11},
                {5, 9, 12},
                {1, 14, 17},
                {3, 8, 11}
        };
        int[] pattern = patterns[selectIndex(courseId, index, patterns.length)];
        return List.of(new TimeSlot(DAYS.get(pattern[0]), pattern[1], pattern[2]));
    }

    private static List<TimeSlot> buildTwoCreditPattern(String courseId, int index) {
        int[][] patterns = {
                {0, 16, 18},
                {1, 16, 18},
                {2, 16, 18},
                {3, 16, 18},
                {4, 13, 15},
                {5, 13, 15}
        };
        int[] pattern = patterns[selectIndex(courseId, index, patterns.length)];
        return List.of(new TimeSlot(DAYS.get(pattern[0]), pattern[1], pattern[2]));
    }

    private static List<TimeSlot> buildSinglePattern(String courseId, int index, int durationHours) {
        int[][] patterns = {
                {0, 8},
                {1, 9},
                {2, 13},
                {3, 14},
                {4, 10},
                {5, 8}
        };
        int[] pattern = patterns[selectIndex(courseId, index, patterns.length)];
        List<TimeSlot> slots = new ArrayList<>();
        slots.add(new TimeSlot(DAYS.get(pattern[0]), pattern[1], pattern[1] + durationHours));
        return slots;
    }

    private static int selectIndex(String key, int index, int size) {
        return Math.floorMod((key.hashCode() * 31) + index * 17, size);
    }

    private record CourseSeed(String id, String name, int credits, String... prerequisites) {
    }
}
