package com.internnova.studentmanager.ui;

import com.internnova.studentmanager.domain.Student;
import com.internnova.studentmanager.report.StudentSummaryTask;
import com.internnova.studentmanager.service.StudentService;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class ConsoleApp {
    private final StudentService service;
    private final Scanner input;
    private final PrintStream output;
    private final List<Thread> backgroundTasks = new ArrayList<>();
    private final List<StudentSummaryTask> summaries = new ArrayList<>();
    private final List<Boolean> displayedSummaries = new ArrayList<>();

    public ConsoleApp(StudentService service, Scanner input, PrintStream output) {
        this.service = service;
        this.input = input;
        this.output = output;
    }

    public void run() {
        output.println("Student Management System");
        output.println("Loaded " + service.getAll().size() + " student record(s).");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Choose an option: ");
            if (choice == null) {
                output.println("\nInput closed. Exiting.");
                break;
            }
            try {
                switch (Integer.parseInt(choice.trim())) {
                    case 1:
                        addStudent();
                        break;
                    case 2:
                        viewStudents();
                        break;
                    case 3:
                        searchStudent();
                        break;
                    case 4:
                        updateStudent();
                        break;
                    case 5:
                        deleteStudent();
                        break;
                    case 6:
                        viewCourses();
                        break;
                    case 7:
                        startSummary();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        output.println("Choose a menu option from 0 to 7.");
                }
            } catch (NumberFormatException exception) {
                output.println("Invalid menu choice. Enter a whole number from 0 to 7.");
            } catch (IOException exception) {
                output.println("Could not save student records: " + exception.getMessage());
            }
            displayCompletedSummaries();
        }
        waitForBackgroundTasks();
        output.println("Goodbye.");
    }

    private void printMenu() {
        output.println("\n===== STUDENT MANAGEMENT MENU =====");
        output.println("1. Add student");
        output.println("2. View all students");
        output.println("3. Search student");
        output.println("4. Update student");
        output.println("5. Delete student");
        output.println("6. List unique courses");
        output.println("7. Generate background summary");
        output.println("0. Exit");
    }

    private void addStudent() throws IOException {
        Integer id = readInteger("Student ID: ", 1, Integer.MAX_VALUE);
        if (id == null) {
            return;
        }
        if (service.findById(id) != null) {
            output.println("A student with ID " + id + " already exists.");
            return;
        }
        String name = readNonBlank("Name: ");
        if (name == null) {
            return;
        }
        String course = readNonBlank("Course: ");
        if (course == null) {
            return;
        }
        Integer age = readInteger("Age (1-120): ", 1, 120);
        if (age == null) {
            return;
        }
        Double marks = readDouble("Marks (0-100): ", 0, Student.MAX_MARKS);
        if (marks == null) {
            return;
        }
        try {
            if (service.add(new Student(id, name, course, age, marks))) {
                output.println("Student added and saved successfully.");
            }
        } catch (IllegalArgumentException exception) {
            output.println("Invalid student details: " + exception.getMessage());
        }
    }

    private void viewStudents() {
        List<Student> students = service.getAll();
        if (students.isEmpty()) {
            output.println("No student records found.");
            return;
        }
        output.println("\nSTUDENT RECORDS");
        for (Student student : students) {
            output.println(student);
        }
    }

    private void searchStudent() {
        Integer id = readInteger("Student ID to search: ", 1, Integer.MAX_VALUE);
        if (id == null) {
            return;
        }
        Student student = service.findById(id);
        if (student == null) {
            output.println("No student found with ID " + id + ".");
        } else {
            output.println("Student found: " + student);
        }
    }

    private void updateStudent() throws IOException {
        Integer id = readInteger("Student ID to update: ", 1, Integer.MAX_VALUE);
        if (id == null) {
            return;
        }
        Student existing = service.findById(id);
        if (existing == null) {
            output.println("No student found with ID " + id + ".");
            return;
        }
        output.println("Enter the updated details for: " + existing.getName());
        String name = readNonBlank("Name: ");
        if (name == null) {
            return;
        }
        String course = readNonBlank("Course: ");
        if (course == null) {
            return;
        }
        Integer age = readInteger("Age (1-120): ", 1, 120);
        if (age == null) {
            return;
        }
        Double marks = readDouble("Marks (0-100): ", 0, Student.MAX_MARKS);
        if (marks == null) {
            return;
        }
        try {
            if (service.update(new Student(id, name, course, age, marks))) {
                output.println("Student updated and saved successfully.");
            }
        } catch (IllegalArgumentException exception) {
            output.println("Invalid student details: " + exception.getMessage());
        }
    }

    private void deleteStudent() throws IOException {
        Integer id = readInteger("Student ID to delete: ", 1, Integer.MAX_VALUE);
        if (id == null) {
            return;
        }
        Student student = service.findById(id);
        if (student == null) {
            output.println("No student found with ID " + id + ".");
        } else if (service.delete(id)) {
            output.println("Deleted and saved: " + student);
        }
    }

    private void viewCourses() {
        if (service.getUniqueCourses().isEmpty()) {
            output.println("No courses found.");
            return;
        }
        output.println("UNIQUE COURSES");
        for (String course : service.getUniqueCourses()) {
            output.println("- " + course);
        }
    }

    private void startSummary() {
        StudentSummaryTask summary = new StudentSummaryTask(service.snapshot());
        Thread task = new Thread(summary, "student-summary-worker");
        summaries.add(summary);
        displayedSummaries.add(false);
        backgroundTasks.add(task);
        task.start();
        output.println("Background summary started.");
    }

    private void waitForBackgroundTasks() {
        for (Thread task : backgroundTasks) {
            try {
                task.join();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                output.println("Interrupted while waiting for the background summary.");
                return;
            }
        }
        displayCompletedSummaries();
    }

    private void displayCompletedSummaries() {
        for (int index = 0; index < backgroundTasks.size(); index++) {
            if (!displayedSummaries.get(index) && !backgroundTasks.get(index).isAlive()) {
                output.println();
                output.print(summaries.get(index).getSummary());
                displayedSummaries.set(index, true);
            }
        }
    }

    private String readNonBlank(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return null;
            }
            if (!value.trim().isEmpty()) {
                return value.trim();
            }
            output.println("Input cannot be blank.");
        }
    }

    private Integer readInteger(String prompt, int minimum, int maximum) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return null;
            }
            try {
                int number = Integer.parseInt(value.trim());
                if (number >= minimum && number <= maximum) {
                    return number;
                }
                output.println("Enter a whole number from " + minimum + " to " + maximum + ".");
            } catch (NumberFormatException exception) {
                output.println("Invalid number. Enter a whole number.");
            }
        }
    }

    private Double readDouble(String prompt, double minimum, double maximum) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return null;
            }
            try {
                double number = Double.parseDouble(value.trim());
                if (Double.isFinite(number) && number >= minimum && number <= maximum) {
                    return number;
                }
                output.println("Enter a number from " + minimum + " to " + maximum + ".");
            } catch (NumberFormatException exception) {
                output.println("Invalid number. Enter a numeric value.");
            }
        }
    }

    private String readLine(String prompt) {
        output.print(prompt);
        output.flush();
        return input.hasNextLine() ? input.nextLine() : null;
    }
}
