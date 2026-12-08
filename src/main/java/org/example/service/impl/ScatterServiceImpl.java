package org.example.service.impl;

import org.example.Contracts.Interface.JobStore;
import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.example.service.ScatterService;
import org.example.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

@Service
public class ScatterServiceImpl implements ScatterService {
    @Autowired
    ScheduleService scheduleService;

    @Autowired
    JobStore jobStore;

    @Override
    public void onJobComplete(Job job){
        for (Job dependentJob : jobStore.findDependents(job.getId())) {
            if (dependentJob.getStatus() == JobStatus.PENDING
                    && dependentJob.getDependentJobs().stream()
                    .allMatch(prerequisite -> prerequisite.getStatus() == JobStatus.SUCCEEDED)) {
                scheduleService.scheduleJob(dependentJob);
            }
        }
    }

    @Override
    public void cascadeFailed(Job job){
        ArrayDeque<Job> pending = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        pending.add(job);

        while (!pending.isEmpty()) {
            Job failedJob = pending.removeFirst();
            if (!visited.add(failedJob.getId())) {
                continue;
            }
            for (Job dependentJob : jobStore.findDependents(failedJob.getId())) {
                if (dependentJob.getStatus() == JobStatus.PENDING
                        || dependentJob.getStatus() == JobStatus.SCHEDULED
                        || dependentJob.getStatus() == JobStatus.RUNNING) {
                    dependentJob.transitionTo(JobStatus.FAILED);
                    pending.addLast(dependentJob);
                }
            }
        }
    }
}
