package com.exam.result;

import com.exam.exam.Exam;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Evaluates answers and stores generated results (Module 4: Result Generation).
 */
public class ResultService implements AnswerEvaluator {
    private final Map<String, ExamResult> results = new ConcurrentHashMap<>();

    @Override
    public ExamResult evaluate(String studentId, Exam exam, Map<Integer, String> studentAnswers) {
        Map<Integer, String> answerKey = exam.getAnswerKey();
        int correct = 0;

        for (Map.Entry<Integer, String> entry : answerKey.entrySet()) {
            String expected = entry.getValue();
            String actual = studentAnswers.get(entry.getKey());
            if (expected != null && expected.equalsIgnoreCase(actual)) {
                correct++;
            }
        }

        ExamResult result = new ExamResult(studentId, exam.getExamId(), correct, answerKey.size(), "GRADED");
        saveResult(result);
        return result;
    }

    public void saveResult(ExamResult result) {
        results.put(buildKey(result.getStudentId(), result.getExamId()), result);
    }

    public Optional<ExamResult> getResult(String studentId, String examId) {
        return Optional.ofNullable(results.get(buildKey(studentId, examId)));
    }

    public Collection<ExamResult> getAllResults() {
        return Collections.unmodifiableCollection(results.values());
    }

    private String buildKey(String studentId, String examId) {
        return studentId + ":" + examId;
    }
}
