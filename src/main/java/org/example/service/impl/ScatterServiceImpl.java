package org.example.service.impl;

import org.example.Contracts.Interface.JobStore;
import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.example.service.ScatterService;
import org.example.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScatterServiceImpl implements ScatterService {
    @Autowired
    ScheduleService scheduleService;

    @Autowired
    JobStore jobStore;

    @Override
    public void onJobComplete(Job job){
        return;
    }

    //dfs method for jobs
    private void dfs(Job job){

    }

    @Override
    public void cascadeFailed(Job job){
        List<Job> dependentJobs = jobStore.findDependents(job.getId());

        for(Job dependentJob: dependentJobs){
            dependentJob.transitionTo(JobStatus.FAILED);
        }
    }
}
