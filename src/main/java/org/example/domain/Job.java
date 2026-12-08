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

    public Timestamp getScheduledTime(){ return this.scheduledTime; }

    public int getPriority(){ return this.priority; }

    public String getJobType(){ return this.jobType;}

    public String getPayload(){ return this.payload;}

    public String getId(){ return this.id; }

    public List<Job> getDependentJobs(){ return this.dependentJobs; }
}