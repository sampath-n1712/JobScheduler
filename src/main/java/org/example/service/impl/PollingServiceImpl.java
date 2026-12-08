package org.example.service.impl;

import org.example.Contracts.Interface.DelayStore;
import org.example.Contracts.Interface.TaskQueue;
import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.example.service.PollingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class PollingServiceImpl implements PollingService {
    @Autowired
    DelayStore delayStore;

    @Autowired
    TaskQueue taskQueue;

    @Scheduled(fixedRate = 10000)
    @Override
    public void pollAndDispatch(){
        List<Job> polledJobs = delayStore.pollDueJobs(Instant.now());

        for(Job polledjob: polledJobs){
            if (polledjob.getStatus() == JobStatus.SCHEDULED) {
                taskQueue.enqueue(polledjob.getPreference(), polledjob);
            }
        }
    }
}
