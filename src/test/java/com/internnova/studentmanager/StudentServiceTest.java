package com.internnova.studentmanager;

import com.internnova.studentmanager.domain.Student;
import com.internnova.studentmanager.persistence.CsvStudentRepository;
import com.internnova.studentmanager.service.StudentService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class StudentServiceTest {
    private StudentServiceTest() {
    }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("student-manager-test-");
        Path dataFile = directory.resolve("students.csv");
        try {
            StudentService service = new StudentService(new CsvStudentRepository(dataFile));
            Student original = new Student(7, "Riley \"RJ\", Morgan", "Computer Science, Java", 20, 92.5);

            check(service.add(original), "A new student should be added.");
            check(!service.add(original), "Duplicate student IDs should be rejected.");
            Student found = service.findById(7);
            check(found != null && found.getName().equals(original.getName())
                    && found.getCourse().equals(original.getCourse()),
                    "The student should be searchable by ID.");
            check(service.getUniqueCourses().contains("Computer Science, Java"),
                    "Course names should be deduplicated without breaking CSV commas.");

            StudentService csvReloaded = new StudentService(new CsvStudentRepository(dataFile));
            Student csvStudent = csvReloaded.findById(7);
            check(csvStudent != null && csvStudent.getName().equals(original.getName())
                    && csvStudent.getCourse().equals(original.getCourse()),
                    "CSV fields containing quotes and commas should survive a reload.");

            Student updated = new Student(7, "Riley Morgan", "Java Development", 21, 95.0);
            check(service.update(updated), "An existing student should be updated.");
            Student updatedRecord = service.findById(7);
            check(updatedRecord != null && updatedRecord.getName().equals(updated.getName())
                    && updatedRecord.getMarks() == updated.getMarks(),
                    "Updated student details should be available.");
            check(!service.update(new Student(8, "Missing Student", "Java", 20, 80)),
                    "Updating a missing ID should fail.");

            StudentService reloaded = new StudentService(new CsvStudentRepository(dataFile));
            List<Student> records = reloaded.getAll();
            check(records.size() == 1 && records.get(0).equals(updated),
                    "Saved records should be restored after reloading.");
            check(reloaded.delete(7), "An existing student should be deleted.");
            check(!reloaded.delete(7), "Deleting a missing student should fail.");
            check(new StudentService(new CsvStudentRepository(dataFile)).getAll().isEmpty(),
                    "Deletion should persist to disk.");

            expectInvalidStudent();
            System.out.println("PASS: StudentService CRUD, validation, CSV escaping, and persistence.");
        } finally {
            Files.deleteIfExists(dataFile);
            Files.deleteIfExists(directory);
        }
    }

    private static void expectInvalidStudent() {
        try {
            new Student(9, "Invalid Student", "Java", 20, 101);
            throw new AssertionError("Marks above 100 should be rejected.");
        } catch (IllegalArgumentException expected) {
            check(expected.getMessage().contains("Marks"), "Validation should explain the invalid marks.");
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
