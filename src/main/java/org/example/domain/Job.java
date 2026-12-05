package org.example.domain;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.List;

import static java.lang.constant.ConstantDescs.NULL;
import static org.example.domain.JobStatus.*;


public class Job {
    private String id;
    private String name;
    private String jobType;
    private String payload;
    private int priority;
    private Timestamp ScheduledTime;
    private AffinityType preference;
    private JobStatus status;
    private List<Job> dependentJobs;

    public void transitionTo(JobStatus jobstatus){
        if(!isValidTransition(this.status, jobstatus)){
            throw new IllegalStateException("Invalid transition " + this.status + " to " + jobstatus);
        }

        this.status=jobstatus;
    }

    private boolean isValidTransition(JobStatus cur, JobStatus jobStatus){
        boolean isValid=false;

        isValid = switch(cur){
            case PENDING -> jobStatus == SCHEDULED;
            case SCHEDULED -> jobStatus == RUNNING;
            case RUNNING -> jobStatus == SUCCEEDED || jobStatus == FAILED;
            default -> false;
        };

        return isValid;
    }

    public JobStatus getStatus(){
        return this.status;
    }

}