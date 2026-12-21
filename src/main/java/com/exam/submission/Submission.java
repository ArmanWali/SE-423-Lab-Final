package com.exam.submission;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a student's submission for an examination (Module 3: Submission Processing).
 */
public class Submission {
    private final String studentId;
    private final String examId;
    private final Map<Integer, String> answers;
    private final LocalDateTime submittedAt;

    public Submission(String studentId, String examId, Map<Integer, String> answers, LocalDateTime submittedAt) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID cannot be blank");
        }
        if (examId == null || examId.isBlank()) {
            throw new IllegalArgumentException("Exam ID cannot be blank");
        }
        this.studentId = studentId;
        this.examId = examId;
        this.answers = answers == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new HashMap<>(answers));
        this.submittedAt = submittedAt == null ? LocalDateTime.now() : submittedAt;
    }

    public String getStudentId() { return studentId; }
    public String getExamId() { return examId; }
    public Map<Integer, String> getAnswers() { return answers; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
}
