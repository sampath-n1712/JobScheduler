package org.example.Contracts.Implementation;

import org.example.Contracts.Interface.TaskQueue;
import org.example.domain.AffinityType;
import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;

@Service
public class InMemoryTaskQueue implements TaskQueue {
    private final Map<AffinityType, BlockingQueue<Job>> topicMap = new ConcurrentHashMap<>();

    public InMemoryTaskQueue(){
        for (AffinityType type : AffinityType.values()){
            topicMap.put(type, new LinkedBlockingDeque<>());
        }
    }

    @Override
    public void enqueue(AffinityType affinity, Job job) {
        job.transitionTo(JobStatus.PENDING);
        topicMap.get(affinity).add(job);
    }

    @Override
    public Job dequeue(AffinityType affinity, Duration timeout) {
        try {
            return topicMap.get(affinity).poll(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
