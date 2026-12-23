package com.internnova.studentmanager.service;

import com.internnova.studentmanager.domain.Student;
import com.internnova.studentmanager.persistence.StudentRepository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class StudentService {
    private final Map<Integer, Student> studentsById = new HashMap<>();
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) throws IOException {
        if (repository == null) {
            throw new IllegalArgumentException("Student repository cannot be null.");
        }
        this.repository = repository;
        for (Student student : repository.load()) {
            studentsById.put(student.getId(), student);
        }
    }

    public boolean add(Student student) throws IOException {
        if (studentsById.containsKey(student.getId())) {
            return false;
        }
        Map<Integer, Student> updated = new HashMap<>(studentsById);
        updated.put(student.getId(), student);
        persistAndReplace(updated);
        return true;
    }

    public List<Student> getAll() {
        List<Student> students = new ArrayList<>(studentsById.values());
        students.sort(Comparator.comparingInt(Student::getId));
        return students;
    }

    public Student findById(int id) {
        return studentsById.get(id);
    }

    public boolean update(Student student) throws IOException {
        if (!studentsById.containsKey(student.getId())) {
            return false;
        }
        Map<Integer, Student> updated = new HashMap<>(studentsById);
        updated.put(student.getId(), student);
        persistAndReplace(updated);
        return true;
    }

    public boolean delete(int id) throws IOException {
        if (!studentsById.containsKey(id)) {
            return false;
        }
        Map<Integer, Student> updated = new HashMap<>(studentsById);
        updated.remove(id);
        persistAndReplace(updated);
        return true;
    }

    public Set<String> getUniqueCourses() {
        Set<String> courses = new HashSet<>();
        for (Student student : studentsById.values()) {
            courses.add(student.getCourse());
        }
        return new TreeSet<>(courses);
    }

    public Collection<Student> snapshot() {
        return new ArrayList<>(getAll());
    }

    private void persistAndReplace(Map<Integer, Student> updated) throws IOException {
        repository.save(updated.values());
        studentsById.clear();
        studentsById.putAll(updated);
    }
}
