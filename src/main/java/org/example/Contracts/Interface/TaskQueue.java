package org.example.Contracts.Interface;

import org.example.domain.AffinityType;
import org.example.domain.Job;

import java.time.Duration;

public interface TaskQueue {
    public void enqueue(AffinityType affinity, Job job);
    public void dequeue(AffinityType affinity, Duration timeout);
}
