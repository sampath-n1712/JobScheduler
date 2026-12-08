# JobScheduler

The scheduler runs jobs only after all jobs in their `dependentJobs` list have
succeeded. Run `./gradlew bootRun --args='--spring.main.web-application-type=none'`
to execute the five-job linear-chain example. It prints each step and a success
message; the scheduler remains running for polling until you stop the process.