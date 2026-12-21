package com.exam.submission;

import com.exam.exam.Exam;
import com.exam.exam.ExamManager;
import com.exam.result.AnswerEvaluator;
import com.exam.result.ExamResult;
import com.exam.student.StudentManager;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Processes exam submissions concurrently using:
 * 1. ExecutorService (thread pool)
 * 2. CompletableFuture (asynchronous answer evaluation)
 * 3. Producer-Consumer (SubmissionQueue)
 * 4. ReentrantLock (prevents duplicate submissions & guarantees thread-safe state)
 */
public class SubmissionProcessor {
    private final StudentManager studentManager;
    private final ExamManager examManager;
    private final AnswerEvaluator answerEvaluator;
    private final SubmissionQueue submissionQueue;
    private final ExecutorService executorService;

    // Lock to prevent duplicate submissions by the same student for the same exam
    private final ReentrantLock submissionLock = new ReentrantLock();
    private final Set<String> processedKeys = new HashSet<>();

    public SubmissionProcessor(StudentManager studentManager,
                               ExamManager examManager,
                               AnswerEvaluator answerEvaluator,
                               SubmissionQueue submissionQueue,
                               int workerThreads) {
        this.studentManager = studentManager;
        this.examManager = examManager;
        this.answerEvaluator = answerEvaluator;
        this.submissionQueue = submissionQueue;
        this.executorService = Executors.newFixedThreadPool(workerThreads);
    }

    /**
     * Enqueues a submission (Producer side) and triggers asynchronous processing (Consumer side).
     */
    public CompletableFuture<ExamResult> submitAsync(Submission submission) {
        try {
            // Producer puts submission into BlockingQueue
            submissionQueue.produce(submission);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(e);
        }

        // Consumer consumes from BlockingQueue asynchronously on ExecutorService
        return CompletableFuture.supplyAsync(() -> {
            try {
                Submission queued = submissionQueue.consume(1000);
                if (queued == null) {
                    throw new IllegalStateException("No submission available in queue");
                }
                return processSingleSubmission(queued);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Submission processing interrupted", e);
            }
        }, executorService);
    }

    /**
     * Validates student, exam, deadline, and duplicate status under a ReentrantLock,
     * then delegates evaluation to AnswerEvaluator.
     */
    public ExamResult processSingleSubmission(Submission submission) {
        if (!studentManager.isRegistered(submission.getStudentId())) {
            throw new IllegalArgumentException("Unregistered student: " + submission.getStudentId());
        }

        Exam exam = examManager.findById(submission.getExamId())
                .orElseThrow(() -> new IllegalArgumentException("Exam not found: " + submission.getExamId()));

        if (exam.isPastDeadline(submission.getSubmittedAt())) {
            throw new IllegalStateException("Submission rejected: past exam deadline for " + submission.getStudentId());
        }

        // Critical section: lock prevents race conditions on duplicate submissions
        String key = submission.getStudentId() + ":" + submission.getExamId();
        submissionLock.lock();
        try {
            if (processedKeys.contains(key)) {
                throw new IllegalStateException("Duplicate submission rejected for student " + submission.getStudentId());
            }
            processedKeys.add(key);
        } finally {
            submissionLock.unlock();
        }

        return answerEvaluator.evaluate(submission.getStudentId(), exam, submission.getAnswers());
    }

    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
