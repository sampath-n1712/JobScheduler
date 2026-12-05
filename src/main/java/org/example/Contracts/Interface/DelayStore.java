package org.example.Contracts.Interface;

import org.example.domain.Job;

import java.time.Instant;

public interface DelayStore {
    public void insertDelayedJob(Job job);
    public void pollDueJobs(Instant now);
}
