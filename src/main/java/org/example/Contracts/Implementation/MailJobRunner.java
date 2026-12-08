package org.example.Contracts.Implementation;

import org.example.Contracts.Interface.JobRunner;
import org.springframework.stereotype.Component;

@Component("mail")
public class MailJobRunner implements JobRunner {
    @Override
    public void run(String payload) throws InterruptedException {
        System.out.printf("[%s] Sending email with payload: %s%n",
                Thread.currentThread().getName(), payload);
        Thread.sleep(300);
    }
}
