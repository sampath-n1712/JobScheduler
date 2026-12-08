package org.example.Contracts.Implementation;

import org.example.domain.Job;
import org.example.domain.JobStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemoryJobStoreTest {
    @Test
    void findsJobsThatListTheParentAsAPrerequisite() {
        InMemoryJobStore store = new InMemoryJobStore();
        Job parent = job("parent");
        Job child = job("child");
        child.setDependentJobs(List.of(parent));

        store.saveAll(List.of(parent, child));

        assertEquals(List.of(child), store.findDependents(parent.getId()));
    }

    private Job job(String id) {
        Job job = new Job();
        job.setId(id);
        job.setStatus(JobStatus.PENDING);
        job.setDependentJobs(List.of());
        return job;
    }
}
