package com.exam.result;

import com.exam.exam.Exam;
import java.util.Map;

/**
 * Abstraction for evaluating student answers (Low Coupling).
 * Allows plugging in AI-based or rule-based evaluators without changing SubmissionProcessor.
 */
public interface AnswerEvaluator {
    ExamResult evaluate(String studentId, Exam exam, Map<Integer, String> studentAnswers);
}
