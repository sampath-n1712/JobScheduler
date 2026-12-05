package org.example.Contracts.Interface;

import org.example.domain.Job;
import org.example.domain.JobStatus;

import java.util.List;
import java.util.Optional;

public interface JobStore {
    void save(Job job);

    void saveAll(List<Job> jobs);

    Optional<Job> findById(String id);

    List<Job> findDependents(String parentJobId);

    Job updateStatus(String jobId, JobStatus nextStatus);
}
