package org.example.Contracts.Interface;

import org.example.domain.Job;

import java.time.Instant;
import java.util.List;

public interface DelayStore {
    void insertDelayedJob(Job job);
    List<Job> pollDueJobs(Instant now);
}
