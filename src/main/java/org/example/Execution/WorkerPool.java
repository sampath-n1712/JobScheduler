package org.example.Execution;

import org.example.Contracts.Interface.JobRunner;
import org.example.Contracts.Interface.TaskQueue;
import org.example.domain.AffinityType;
import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.example.service.ScatterService;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class WorkerPool {
    private final AffinityType affinity;
    private final int maxConcurrency;
    private final TaskQueue taskQueue;
    private final Map<String, JobRunner> runners;
    private final ScatterService scatterService;

    private final ExecutorService executor;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public WorkerPool(
            AffinityType affinity,
            int maxConcurrency,
            TaskQueue taskQueue,
            Map<String, JobRunner> runners,
            ScatterService scatterService) {
        this.affinity = affinity;
        this.maxConcurrency = maxConcurrency;
        this.taskQueue = taskQueue;
        this.runners = Map.copyOf(runners);
        this.scatterService = scatterService;
        this.executor = Executors.newFixedThreadPool(maxConcurrency, r -> {
            Thread t = new Thread(r);
            t.setName("worker-" + affinity.name().toLowerCase() + "-" + t.getId());
            return t;
        });
    }

    public void start() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        for (int i = 0; i < maxConcurrency; i++) {
            executor.submit(this::executeLoop);
        }
    }

    public void shutdown() {
        if (!running.compareAndSet(true, false)) {
            return;
        }
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public void executeLoop() {
        while (running.get() && !Thread.currentThread().isInterrupted()) {
            Job job = null;
            try {
                job = taskQueue.dequeue(affinity, Duration.ofMillis(500));
                if (job == null) {
                    continue; // Timeout reached; re-check running flag
                }

                JobRunner runner = runners.get(job.getJobType());
                if (runner == null) {
                    throw new IllegalArgumentException("No JobRunner registered for type: " + job.getJobType());
                }

                job.transitionTo(JobStatus.RUNNING);
                runner.run(job.getPayload());
                job.transitionTo(JobStatus.SUCCEEDED);

                scatterService.onJobComplete(job);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                if (job != null) {
                    job.transitionTo(JobStatus.FAILED);
                    scatterService.cascadeFailed(job);
                }
                System.err.printf("Job failed (%s): %s%n",
                        job != null ? job.getId() : "unknown", e.getMessage());
            }
        }
    }
}