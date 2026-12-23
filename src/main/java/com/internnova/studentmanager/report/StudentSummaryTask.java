package com.internnova.studentmanager.report;

import com.internnova.studentmanager.domain.Student;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class StudentSummaryTask implements Runnable {
    private final Collection<Student> students;
    private volatile String summary;

    public StudentSummaryTask(Collection<Student> students) {
        this.students = students;
    }

    public String getSummary() {
        return summary;
    }

    @Override
    public void run() {
        Set<String> courses = new HashSet<>();
        double totalMarks = 0;
        for (Student student : students) {
            courses.add(student.getCourse());
            totalMarks += student.getMarks();
        }
        double average = students.isEmpty() ? 0 : totalMarks / students.size();
        summary = String.format(Locale.ROOT,
                "BACKGROUND STUDENT SUMMARY [%s]%nTotal students: %d%nUnique courses: %d%n"
                        + "Average marks: %.2f%nSummary task complete.%n",
                Thread.currentThread().getName(), students.size(), courses.size(), average);
    }
}
