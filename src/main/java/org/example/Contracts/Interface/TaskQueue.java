package org.example.Contracts.Interface;

import org.example.domain.AffinityType;
import org.example.domain.Job;

import java.time.Duration;

public interface TaskQueue {
    void enqueue(AffinityType affinity, Job job);
    Job dequeue(AffinityType affinity, Duration timeout);
}
