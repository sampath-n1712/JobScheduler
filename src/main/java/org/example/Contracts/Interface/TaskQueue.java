package org.example.Contracts.Interface;

import java.time.Duration;

public interface TaskQueue {
    public void enqueue(AffinityType affinity, Job job);
    public void dequeue(AffinityType affinity, Duration timeout);
}
