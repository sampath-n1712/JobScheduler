package org.example.Contracts.Interface;

@FunctionalInterface
public interface JobRunner {
    void run(String payload) throws InterruptedException;
}
