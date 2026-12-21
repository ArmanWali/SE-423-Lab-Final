# TDD Red-Green-Refactor Log (Q1)

Feature developed with Test-Driven Development (TDD): **Duplicate Submission Prevention & Exam Deadline Enforcement**.

## Step 1: RED (Write Failing Tests First)
We first wrote two JUnit 5 tests in `OnlineExamSystemTest.java` before implementing duplicate/deadline checks in `SubmissionProcessor`:
1. `testDuplicateSubmissionIsRejected()` — submits twice for `S1` on `EXAM-1` and asserts `IllegalStateException("Duplicate submission...")`.
2. `testSubmissionPastDeadlineIsRejected()` — submits 1 second after `exam.getDeadline()` and asserts `IllegalStateException("past exam deadline")`.

**Result:** `mvn test` **FAILED** (Red) because `SubmissionProcessor` accepted both the duplicate submission and the late submission.

## Step 2: GREEN (Write Minimal Code to Pass)
In `SubmissionProcessor.processSingleSubmission(Submission)`:
1. Added `if (exam.isPastDeadline(submission.getSubmittedAt())) throw new IllegalStateException(...)`.
2. Added a `Set<String> processedKeys` guarded by a `ReentrantLock` to reject any repeat `studentId:examId` pair.

**Result:** `mvn test` **PASSED** (Green) — all 5 unit tests pass.

## Step 3: REFACTOR (Clean Up Without Changing Behavior)
1. Extracted deadline check into `Exam.isPastDeadline(LocalDateTime)` for better encapsulation and high cohesion.
2. Wrapped `submissionLock.unlock()` inside a `finally` block so locks are never leaked even if an exception occurs.
3. Re-ran `mvn test` — all tests remained **GREEN**.
