package com.exam.submission;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Producer-Consumer shared buffer using BlockingQueue.
 * Producers (students) enqueue submissions; Consumers (worker threads) dequeue them.
 */
public class SubmissionQueue {
    private final BlockingQueue<Submission> queue = new LinkedBlockingQueue<>();

    public void produce(Submission submission) throws InterruptedException {
        queue.put(submission);
    }

    public Submission consume(long timeoutMillis) throws InterruptedException {
        return queue.poll(timeoutMillis, TimeUnit.MILLISECONDS);
    }

    public int size() {
        return queue.size();
    }
}
