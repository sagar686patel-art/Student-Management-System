package com.internnova.studentmanager.domain;

import java.util.Locale;
import java.util.Objects;

public final class Student extends Person {
    public static final double MAX_MARKS = 100.0;

    private final int id;
    private final String course;
    private final double marks;

    public Student(int id, String name, String course, int age, double marks) {
        super(name, age);
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be a positive number.");
        }
        this.id = id;
        this.course = validateText(course, "Course", 100);
        if (!Double.isFinite(marks) || marks < 0 || marks > MAX_MARKS) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        this.marks = marks;
    }

    public int getId() {
        return id;
    }

    public String getCourse() {
        return course;
    }

    public double getMarks() {
        return marks;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "ID: %d | Name: %s | Course: %s | Age: %d | Marks: %.1f",
                id, getName(), course, getAge(), marks);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Student)) {
            return false;
        }
        Student student = (Student) other;
        return id == student.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
