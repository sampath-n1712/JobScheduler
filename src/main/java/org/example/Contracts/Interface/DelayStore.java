package org.example.Contracts.Interface;

import java.time.Instant;

public interface DelayStore {
    public void insertDelayedJob(Job job);
    public void pollDueJobs(Instant now);
}
