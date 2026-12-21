package com.exam.student;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages registered students (High Cohesion: only student registration & lookup).
 */
public class StudentManager {
    private final Map<String, Student> students = new ConcurrentHashMap<>();

    public void registerStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        students.put(student.getStudentId(), student);
    }

    public Optional<Student> findById(String studentId) {
        return Optional.ofNullable(students.get(studentId));
    }

    public boolean isRegistered(String studentId) {
        return students.containsKey(studentId);
    }
}
