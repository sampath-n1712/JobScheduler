package org.example.service;

import org.example.domain.Job;

public interface ScatterService {
    void onJobComplete(Job job);
    void cascadeFailed(Job job);
}
