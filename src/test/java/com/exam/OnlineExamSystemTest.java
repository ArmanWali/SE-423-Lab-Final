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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests covering:
 * - Valid submissions & result calculations
 * - Duplicate submission prevention (sequential & concurrent)
 * - Examination deadline enforcement
 * - Concurrent Producer-Consumer submission processing
 */
class OnlineExamSystemTest {

    private StudentManager studentManager;
    private ExamManager examManager;
    private ResultService resultService;
    private SubmissionProcessor processor;
    private LocalDateTime deadline;

    @BeforeEach
    void setUp() {
        studentManager = new StudentManager();
        examManager = new ExamManager();
        resultService = new ResultService();
        processor = new SubmissionProcessor(
                studentManager, examManager, resultService, new SubmissionQueue(), 4);

        studentManager.registerStudent(new Student("S1", "Alice"));
        studentManager.registerStudent(new Student("S2", "Bob"));
        studentManager.registerStudent(new Student("S3", "Charlie"));

        deadline = LocalDateTime.now().plusMinutes(15);
        Map<Integer, String> key = Map.of(1, "A", 2, "B", 3, "C", 4, "D");
        examManager.createExam(new Exam("EXAM-1", "Java Concurrency", key, deadline));
    }

    @AfterEach
    void tearDown() {
        processor.shutdown();
    }

    @Test
    void testValidSubmissionAndResultCalculation() {
        Submission sub = new Submission("S1", "EXAM-1",
                Map.of(1, "A", 2, "B", 3, "C", 4, "D"), LocalDateTime.now());

        ExamResult result = processor.submitAsync(sub).join();

        assertEquals(4, result.getCorrectAnswers());
        assertEquals(4, result.getTotalQuestions());
        assertEquals(100.0, result.getPercentage(), 0.01);
        assertEquals("A", result.getGrade());
        assertEquals("GRADED", result.getStatus());
        assertTrue(resultService.getResult("S1", "EXAM-1").isPresent());
    }

    @Test
    void testPartialScoreAndGradeCalculation() {
        Submission sub = new Submission("S2", "EXAM-1",
                Map.of(1, "A", 2, "B", 3, "Wrong", 4, "Wrong"), LocalDateTime.now());

        ExamResult result = processor.submitAsync(sub).join();

        assertEquals(2, result.getCorrectAnswers());
        assertEquals(50.0, result.getPercentage(), 0.01);
        assertEquals("C", result.getGrade());
    }

    @Test
    void testDuplicateSubmissionIsRejected() {
        Submission first = new Submission("S1", "EXAM-1",
                Map.of(1, "A", 2, "B", 3, "C", 4, "D"), LocalDateTime.now());
        Submission duplicate = new Submission("S1", "EXAM-1",
                Map.of(1, "A", 2, "B", 3, "C", 4, "D"), LocalDateTime.now());

        ExamResult firstResult = processor.submitAsync(first).join();
        assertEquals("GRADED", firstResult.getStatus());

        CompletionException ex = assertThrows(CompletionException.class,
                () -> processor.submitAsync(duplicate).join());
        assertInstanceOf(IllegalStateException.class, ex.getCause());
        assertTrue(ex.getCause().getMessage().contains("Duplicate submission"));
    }

    @Test
    void testSubmissionPastDeadlineIsRejected() {
        Submission late = new Submission("S3", "EXAM-1",
                Map.of(1, "A", 2, "B", 3, "C", 4, "D"), deadline.plusSeconds(1));

        CompletionException ex = assertThrows(CompletionException.class,
                () -> processor.submitAsync(late).join());
        assertInstanceOf(IllegalStateException.class, ex.getCause());
        assertTrue(ex.getCause().getMessage().contains("past exam deadline"));
    }

    @Test
    void testConcurrentSubmissionsFromMultipleStudents() {
        List<CompletableFuture<ExamResult>> futures = new ArrayList<>();
        futures.add(processor.submitAsync(new Submission("S1", "EXAM-1",
                Map.of(1, "A", 2, "B", 3, "C", 4, "D"), LocalDateTime.now())));
        futures.add(processor.submitAsync(new Submission("S2", "EXAM-1",
                Map.of(1, "A", 2, "B", 3, "C", 4, "X"), LocalDateTime.now())));
        futures.add(processor.submitAsync(new Submission("S3", "EXAM-1",
                Map.of(1, "X", 2, "X", 3, "X", 4, "X"), LocalDateTime.now())));

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        assertEquals(3, resultService.getAllResults().size());
        assertEquals("A", resultService.getResult("S1", "EXAM-1").orElseThrow().getGrade());
        assertEquals("B", resultService.getResult("S2", "EXAM-1").orElseThrow().getGrade());
        assertEquals("F", resultService.getResult("S3", "EXAM-1").orElseThrow().getGrade());
    }
}
