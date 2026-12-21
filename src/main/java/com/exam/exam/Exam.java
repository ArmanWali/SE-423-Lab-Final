package com.exam.exam;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Exam domain model (Module 2: Examination Management).
 * Holds the answer key and deadline for an examination session.
 */
public class Exam {
    private final String examId;
    private final String title;
    private final Map<Integer, String> answerKey;
    private final LocalDateTime deadline;

    public Exam(String examId, String title, Map<Integer, String> answerKey, LocalDateTime deadline) {
        if (examId == null || examId.isBlank()) {
            throw new IllegalArgumentException("Exam ID cannot be blank");
        }
        if (answerKey == null || answerKey.isEmpty()) {
            throw new IllegalArgumentException("Answer key cannot be empty");
        }
        if (deadline == null) {
            throw new IllegalArgumentException("Exam deadline cannot be null");
        }
        this.examId = examId;
        this.title = title;
        this.answerKey = Collections.unmodifiableMap(new HashMap<>(answerKey));
        this.deadline = deadline;
    }

    public String getExamId() {
        return examId;
    }

    public String getTitle() {
        return title;
    }

    public Map<Integer, String> getAnswerKey() {
        return answerKey;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    /**
     * Checks whether the given submission time is past the exam deadline.
     */
    public boolean isPastDeadline(LocalDateTime submissionTime) {
        return submissionTime.isAfter(deadline);
    }
}
