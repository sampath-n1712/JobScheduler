package org.example.Contracts.Implementation;

import org.example.Contracts.Interface.DelayStore;
import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class MinHeapDelayStore implements DelayStore {

    private final PriorityQueue<Job> delayStore = new PriorityQueue<>(Comparator.comparing(Job::getScheduledTime)
            .thenComparing(Comparator.comparingInt(Job::getPriority).reversed()));
    private final ReentrantLock lock = new ReentrantLock();

    @Override
    public void insertDelayedJob(Job job) {
        lock.lock();
        try {
            job.transitionTo(JobStatus.SCHEDULED);
            delayStore.offer(job);
        }finally {
            lock.unlock();
        }
    }

    @Override
    public List<Job> pollDueJobs(Instant now) {
        lock.lock();
        List<Job> dueJobs = new ArrayList<>();
        try {
           while(!delayStore.isEmpty() && !delayStore.peek().getScheduledTime().toInstant().isAfter(now)){
               dueJobs.add(delayStore.poll());
           }
        } finally {
            lock.unlock();
        }
        return dueJobs;
    }
}
