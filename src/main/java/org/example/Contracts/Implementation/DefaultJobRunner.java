package org.example.Contracts.Implementation;

import org.example.Contracts.Interface.JobRunner;
import org.springframework.stereotype.Component;

@Component("default")
public class DefaultJobRunner implements JobRunner {
    @Override
    public void run(String payload) throws InterruptedException {
        System.out.printf("[%s] POST webhook: %s%n",
                Thread.currentThread().getName(), payload);
        Thread.sleep(200);
    }
}
