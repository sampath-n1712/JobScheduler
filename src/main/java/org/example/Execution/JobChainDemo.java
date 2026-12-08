package org.example.Execution;

import org.example.Contracts.Interface.JobStore;
import org.example.domain.AffinityType;
import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.example.service.PollingService;
import org.example.service.ScheduleService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class JobChainDemo implements CommandLineRunner {
    private final JobStore jobStore;
    private final ScheduleService scheduleService;
    private final PollingService pollingService;
    private final WorkerPool workerPool;

    public JobChainDemo(
            JobStore jobStore,
            ScheduleService scheduleService,
            PollingService pollingService,
            WorkerPool workerPool) {
        this.jobStore = jobStore;
        this.scheduleService = scheduleService;
        this.pollingService = pollingService;
        this.workerPool = workerPool;
    }

    @Override
    public void run(String... args) throws Exception {
        List<Job> jobs = createLinearChain();
        jobStore.saveAll(jobs);

        workerPool.start();
        try {
            scheduleService.scheduleJob(jobs.get(0));
            awaitCompletion(jobs.get(jobs.size() - 1));
        } finally {
            workerPool.shutdown();
        }

        if (jobs.stream().anyMatch(job -> job.getStatus() != JobStatus.SUCCEEDED)) {
            throw new IllegalStateException("The five-job example did not complete successfully");
        }
        System.out.println("Five-job linear chain completed successfully.");
    }

    private List<Job> createLinearChain() {
        List<Job> jobs = new ArrayList<>();
        Job previous = null;
        for (int i = 1; i <= 5; i++) {
            Job job = new Job();
            job.setId("job-" + i);
            job.setName("Linear chain job " + i);
            job.setJobType("default");
            job.setPayload("step " + i);
            job.setPriority(0);
            job.setScheduledTime(Timestamp.from(Instant.now()));
            job.setPreference(AffinityType.Regular);
            job.setStatus(JobStatus.PENDING);
            job.setDependentJobs(previous == null ? List.of() : List.of(previous));
            jobs.add(job);
            previous = job;
        }
        return jobs;
    }

    private void awaitCompletion(Job lastJob) throws InterruptedException {
        Instant deadline = Instant.now().plus(Duration.ofSeconds(30));
        while (lastJob.getStatus() == JobStatus.PENDING
                || lastJob.getStatus() == JobStatus.SCHEDULED
                || lastJob.getStatus() == JobStatus.RUNNING) {
            if (Instant.now().isAfter(deadline)) {
                throw new IllegalStateException("Timed out waiting for the five-job example");
            }
            pollingService.pollAndDispatch();
            Thread.sleep(25);
        }
    }
}
