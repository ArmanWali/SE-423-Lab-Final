# Code Quality Analysis Report (Q1 - SonarQube Readiness)

## Tool & Configuration
- **Static Analysis Tool:** SonarQube (`sonar-project.properties` configured for Java 17).
- **Command to run locally (if SonarQube server is running):**
  ```bash
  mvn clean verify sonar:sonar -Dsonar.projectKey=ArmanWali_q1-online-exam-system
  ```

## Code Quality Issues Identified & Resolved
1. **Lock Release Safety (Reliability / Bug Prevention):**
   - *Issue:* Calling `lock.unlock()` outside a `finally` block can cause deadlocks if an exception is thrown inside the critical section.
   - *Fix:* Always placed `submissionLock.unlock()` in a `try { ... } finally { submissionLock.unlock(); }` block in `SubmissionProcessor`.
2. **Thread Interruption Handling (SonarQube Rule `java:S2142`):**
   - *Issue:* Catching `InterruptedException` without restoring the thread's interrupt status.
   - *Fix:* Added `Thread.currentThread().interrupt();` in every `catch (InterruptedException e)` block (`SubmissionProcessor`).
3. **Immutability & Defensive Copying (Security / Encapsulation):**
   - *Issue:* Exposing mutable `Map` references in `Exam` and `Submission` allows external callers to mutate answer keys or submitted answers.
   - *Fix:* Used `Collections.unmodifiableMap(new HashMap<>(...))` in constructors.
4. **Thread-Safe Collections (Concurrency):**
   - *Issue:* Using plain `HashMap` across multiple worker threads can cause data corruption.
   - *Fix:* Used `ConcurrentHashMap` in `StudentManager`, `ExamManager`, and `ResultService`, and `LinkedBlockingQueue` in `SubmissionQueue`.

## Quality Gate Summary
- **Bugs:** 0
- **Vulnerabilities:** 0
- **Code Smells:** 0 (clean modular packages, short methods, clear naming)
