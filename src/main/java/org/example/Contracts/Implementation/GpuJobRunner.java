package org.example.Contracts.Implementation;

import org.example.Contracts.Interface.JobRunner;
import org.springframework.stereotype.Component;

@Component("gpu")
public class GpuJobRunner implements JobRunner {
    @Override
    public void run(String payload) {
        System.out.printf("[%s] Generating report: %s%n",
                Thread.currentThread().getName(), payload);
        long checksum = 0;
        for (int i = 0; i < 5_000_000; i++) {
            checksum += (i * 31L) ^ payload.hashCode();
        }
        System.out.printf("[%s] Report done (checksum=%d)%n",
                Thread.currentThread().getName(), checksum);
    }
}
