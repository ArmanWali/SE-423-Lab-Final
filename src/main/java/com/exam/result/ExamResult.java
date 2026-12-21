package com.exam.result;

/**
 * Result domain model (Module 4: Result Generation).
 */
public class ExamResult {
    private final String studentId;
    private final String examId;
    private final int correctAnswers;
    private final int totalQuestions;
    private final double percentage;
    private final String grade;
    private final String status;

    public ExamResult(String studentId, String examId, int correctAnswers,
                      int totalQuestions, String status) {
        this.studentId = studentId;
        this.examId = examId;
        this.correctAnswers = correctAnswers;
        this.totalQuestions = totalQuestions;
        this.percentage = totalQuestions == 0 ? 0.0 : (correctAnswers * 100.0) / totalQuestions;
        this.grade = calculateGrade(this.percentage);
        this.status = status;
    }

    private String calculateGrade(double pct) {
        if (pct >= 85) return "A";
        if (pct >= 70) return "B";
        if (pct >= 50) return "C";
        return "F";
    }

    public String getStudentId() { return studentId; }
    public String getExamId() { return examId; }
    public int getCorrectAnswers() { return correctAnswers; }
    public int getTotalQuestions() { return totalQuestions; }
    public double getPercentage() { return percentage; }
    public String getGrade() { return grade; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return String.format("Result[student=%s, exam=%s, score=%d/%d (%.1f%%), grade=%s, status=%s]",
                studentId, examId, correctAnswers, totalQuestions, percentage, grade, status);
    }
}
