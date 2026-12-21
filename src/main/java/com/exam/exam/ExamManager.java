package com.exam.exam;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages examination sessions (High Cohesion: only exam creation & lookup).
 */
public class ExamManager {
    private final Map<String, Exam> exams = new ConcurrentHashMap<>();

    public void createExam(Exam exam) {
        if (exam == null) {
            throw new IllegalArgumentException("Exam cannot be null");
        }
        exams.put(exam.getExamId(), exam);
    }

    public Optional<Exam> findById(String examId) {
        return Optional.ofNullable(exams.get(examId));
    }
}
