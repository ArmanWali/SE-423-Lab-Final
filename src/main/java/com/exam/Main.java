package com.exam;

import com.exam.exam.Exam;
import com.exam.exam.ExamManager;
import com.exam.result.ExamResult;
import com.exam.result.ResultService;
import com.exam.student.Student;
import com.exam.student.StudentManager;
import com.exam.submission.Submission;
import com.exam.submission.SubmissionProcessor;
import com.exam.submission.SubmissionQueue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Demonstration of concurrent examination submission processing.
 * Shows valid concurrent submissions, duplicate prevention, and deadline enforcement.
 */
public class Main {
    public static void main(String[] args) {
        StudentManager studentManager = new StudentManager();
        ExamManager examManager = new ExamManager();
        ResultService resultService = new ResultService();
        SubmissionQueue queue = new SubmissionQueue();
        SubmissionProcessor processor = new SubmissionProcessor(
                studentManager, examManager, resultService, queue, 4);

        // 1. Register students
        studentManager.registerStudent(new Student("S101", "Ali"));
        studentManager.registerStudent(new Student("S102", "Sara"));
        studentManager.registerStudent(new Student("S103", "Bilal"));
        studentManager.registerStudent(new Student("S104", "Ayesha"));

        // 2. Create an exam with deadline 10 minutes from now
        Map<Integer, String> answerKey = Map.of(1, "A", 2, "B", 3, "C", 4, "D");
        LocalDateTime deadline = LocalDateTime.now().plusMinutes(10);
        examManager.createExam(new Exam("SE423L-FINAL", "Software Construction Final", answerKey, deadline));

        // 3. Prepare concurrent submissions (including a duplicate and a late submission)
        List<Submission> submissions = List.of(
                new Submission("S101", "SE423L-FINAL", Map.of(1, "A", 2, "B", 3, "C", 4, "D"), LocalDateTime.now()),
                new Submission("S102", "SE423L-FINAL", Map.of(1, "A", 2, "B", 3, "X", 4, "D"), LocalDateTime.now()),
                new Submission("S103", "SE423L-FINAL", Map.of(1, "A", 2, "X", 3, "X", 4, "D"), LocalDateTime.now()),
                // Duplicate submission by S101
                new Submission("S101", "SE423L-FINAL", Map.of(1, "A", 2, "B", 3, "C", 4, "D"), LocalDateTime.now()),
                // Late submission by S104 (past deadline)
                new Submission("S104", "SE423L-FINAL", Map.of(1, "A", 2, "B", 3, "C", 4, "D"), deadline.plusMinutes(5))
        );

        System.out.println("=== Starting Concurrent Exam Submission Processing ===");
        List<CompletableFuture<Void>> tasks = new ArrayList<>();

        for (Submission sub : submissions) {
            CompletableFuture<Void> task = processor.submitAsync(sub)
                    .thenAccept(result -> System.out.println("[SUCCESS] [" + Thread.currentThread().getName() + "] " + result))
                    .exceptionally(ex -> {
                        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                        System.out.println("[REJECTED] [" + Thread.currentThread().getName() + "] " + cause.getMessage());
                        return null;
                    });
            tasks.add(task);
        }

        // Wait for all asynchronous evaluations to finish
        CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0])).join();

        System.out.println("\n=== Final Stored Results (" + resultService.getAllResults().size() + ") ===");
        for (ExamResult r : resultService.getAllResults()) {
            System.out.println("  " + r);
        }

        processor.shutdown();
    }
}
