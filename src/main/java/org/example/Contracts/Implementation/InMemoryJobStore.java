package org.example.Contracts.Implementation;

import org.example.Contracts.Interface.JobStore;
import org.example.domain.Job;

import java.util.List;

public class InMemoryJobStore implements JobStore {
    private

    @Override
    public void save(Job job) {

    }

    @Override
    public void saveAll(List<Job> jobs) {

    }

    @Override
    public Job findById(String id) {
        return null;
    }
}
