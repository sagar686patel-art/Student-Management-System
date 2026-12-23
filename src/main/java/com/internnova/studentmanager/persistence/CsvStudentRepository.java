package com.internnova.studentmanager.persistence;

import com.internnova.studentmanager.domain.Student;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CsvStudentRepository implements StudentRepository {
    private static final String HEADER = "id,name,course,age,marks";
    private final Path file;

    public CsvStudentRepository(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Data file path cannot be null.");
        }
        this.file = file.toAbsolutePath().normalize();
    }

    @Override
    public List<Student> load() throws IOException {
        List<Student> students = new ArrayList<>();
        if (!Files.exists(file)) {
            return students;
        }

        Map<Integer, Student> studentsById = new HashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (!HEADER.equals(header)) {
                throw new IOException("Unexpected CSV header in " + file + ".");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    List<String> fields = parseCsvLine(line);
                    if (fields.size() != 5) {
                        throw new IllegalArgumentException("Expected 5 columns.");
                    }
                    Student student = new Student(
                            Integer.parseInt(fields.get(0)),
                            fields.get(1),
                            fields.get(2),
                            Integer.parseInt(fields.get(3)),
                            Double.parseDouble(fields.get(4)));
                    if (studentsById.put(student.getId(), student) != null) {
                        throw new IllegalArgumentException("Duplicate student ID " + student.getId() + ".");
                    }
                } catch (IOException exception) {
                    throw new IOException("Invalid CSV record at line " + lineNumber
                            + " in " + file + ": " + exception.getMessage(), exception);
                } catch (IllegalArgumentException exception) {
                    throw new IOException("Invalid student record at line " + lineNumber
                            + " in " + file + ": " + exception.getMessage(), exception);
                }
            }
        }
        students.addAll(studentsById.values());
        students.sort(Comparator.comparingInt(Student::getId));
        return students;
    }

    @Override
    public void save(Collection<Student> students) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path temporaryFile = Files.createTempFile(parent, "students-", ".tmp");
        try {
            List<Student> sortedStudents = new ArrayList<>(students);
            sortedStudents.sort(Comparator.comparingInt(Student::getId));
            try (BufferedWriter writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Student student : sortedStudents) {
                    writer.write(student.getId() + ","
                            + encode(student.getName()) + ","
                            + encode(student.getCourse()) + ","
                            + student.getAge() + ","
                            + Double.toString(student.getMarks()));
                    writer.newLine();
                }
            }
            try {
                Files.move(temporaryFile, file,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    private static String encode(String value) {
        if (value.indexOf(',') < 0 && value.indexOf('"') < 0) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsvLine(String line) throws IOException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean quoteClosed = false;

        for (int index = 0; index < line.length(); index++) {
            char current = line.charAt(index);
            if (quoted) {
                if (current == '"') {
                    if (index + 1 < line.length() && line.charAt(index + 1) == '"') {
                        field.append('"');
                        index++;
                    } else {
                        quoted = false;
                        quoteClosed = true;
                    }
                } else {
                    field.append(current);
                }
            } else if (quoteClosed) {
                if (current != ',') {
                    throw new IOException("Unexpected character after a quoted CSV field.");
                }
                fields.add(field.toString());
                field.setLength(0);
                quoteClosed = false;
            } else if (current == '"') {
                if (field.length() != 0) {
                    throw new IOException("Quote found inside an unquoted CSV field.");
                }
                quoted = true;
            } else if (current == ',') {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }

        if (quoted) {
            throw new IOException("Unterminated quoted CSV field.");
        }
        fields.add(field.toString());
        return fields;
    }
}
