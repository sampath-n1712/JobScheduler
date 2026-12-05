package org.example.service.impl;

import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.example.service.ValidatorService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ValidatorServiceImpl implements ValidatorService {
    @Override
    public boolean validateChain(Job job){
        List<Job> depsJob = job.getDependentJobs();

        if (depsJob == null || depsJob.isEmpty()) {
            return true;
        }

        for(Job curJob: depsJob){
            if(curJob==null || JobStatus.SUCCEEDED!=curJob.getStatus()){
                return false;
            }
        }

        return true;
    }
}
