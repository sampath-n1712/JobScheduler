package org.example.Execution;

import org.example.Contracts.Interface.JobRunner;
import org.example.Contracts.Interface.TaskQueue;
import org.example.domain.AffinityType;
import org.example.service.ScatterService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class WorkerPoolConfiguration {
    @Bean(destroyMethod = "shutdown")
    public WorkerPool regularWorkerPool(
            TaskQueue taskQueue,
            Map<String, JobRunner> runners,
            ScatterService scatterService) {
        return new WorkerPool(AffinityType.Regular, 2, taskQueue, runners, scatterService);
    }
}
