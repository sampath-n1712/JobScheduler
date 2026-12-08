package org.example.domain;

import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

import static org.example.domain.JobStatus.*;

@Data
public class Job {
    private String id;
    private String name;
    private String jobType;
    private String payload;
    private int priority;
    private Timestamp scheduledTime;
    private AffinityType preference;
    private volatile JobStatus status;
    private List<Job> dependentJobs;

    public synchronized void transitionTo(JobStatus nextStatus){
        if(!isValidTransition(this.status, nextStatus)){
            throw new IllegalStateException("Invalid transition " + this.status + " to " + nextStatus);
        }

        this.status=nextStatus;
    }

    private boolean isValidTransition(JobStatus cur, JobStatus jobStatus){
        return switch(cur){
            case PENDING -> jobStatus == SCHEDULED || jobStatus == FAILED;
            case SCHEDULED -> jobStatus == RUNNING || jobStatus == FAILED;
            case RUNNING -> jobStatus == SUCCEEDED || jobStatus == FAILED;
            case SUCCEEDED, FAILED -> false;
        };
    }

    public JobStatus getStatus(){
        return this.status;
    }

    public Timestamp getScheduledTime(){ return this.scheduledTime; }

    public int getPriority(){ return this.priority; }

    public String getJobType(){ return this.jobType;}

    public String getPayload(){ return this.payload;}

    public String getId(){ return this.id; }

    public List<Job> getDependentJobs(){ return this.dependentJobs; }
}