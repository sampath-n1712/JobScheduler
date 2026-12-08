package org.example.Contracts.Implementation;

import org.example.Contracts.Interface.JobStore;
import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Repository
public class InMemoryJobStore implements JobStore {
    private final ConcurrentHashMap<String, Job> jobsById = new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, List<String>> dependentsIndex = new ConcurrentHashMap<>();

    @Override
    public void save(Job job) {
        Job existing = jobsById.putIfAbsent(job.getId(), job);
        if (existing != null) {
            throw new IllegalStateException("Duplicate job ID: " + job.getId());
        }

        if (job.getDependentJobs() != null && !job.getDependentJobs().isEmpty()) {
            dependentsIndex.put(job.getId(),
                    job.getDependentJobs().stream()
                            .map(Job::getId)
                            .toList());
        }
    }

    @Override
    public void saveAll(List<Job> jobs) {
        for (Job job : jobs) {
            if (jobsById.containsKey(job.getId())) {
                throw new IllegalStateException("Duplicate job ID in chain: " + job.getId());
            }
        }
        jobs.forEach(this::save);
    }

    @Override
    public Optional<Job> findById(String id) {
        return Optional.ofNullable(jobsById.get(id));
    }

    @Override
    public List<Job> findDependents(String parentJobId) {
        List<String> childIds = dependentsIndex.getOrDefault(parentJobId, Collections.emptyList());
        return childIds.stream()
                .map(jobsById::get)
                .filter(job -> job != null)
                .collect(Collectors.toList());
    }

    @Override
    public Job updateStatus(String jobId, JobStatus nextStatus) {
        Job updated = jobsById.computeIfPresent(jobId, (id, job) -> {
            job.transitionTo(nextStatus);
            return job;
        });

        if (updated == null) {
            throw new IllegalArgumentException("Job not found: " + jobId);
        }
        return updated;
    }
}
