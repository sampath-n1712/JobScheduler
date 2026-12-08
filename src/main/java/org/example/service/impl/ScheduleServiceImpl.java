package org.example.service.impl;

import org.example.Contracts.Interface.DelayStore;
import org.example.domain.Job;
import org.example.service.ScheduleService;
import org.example.service.ValidatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ScheduleServiceImpl implements ScheduleService {
    @Autowired
    ValidatorService validatorService;

    @Autowired
    DelayStore delayStore;

    @Override
    public void scheduleJob(Job job){
        synchronized (job) {
            if (job.getStatus() != org.example.domain.JobStatus.PENDING) {
                return;
            }
            if (!validatorService.validateChain(job)) {
                throw new IllegalStateException("Prerequisite jobs have not succeeded");
            }
            delayStore.insertDelayedJob(job);
        }
    }
}
