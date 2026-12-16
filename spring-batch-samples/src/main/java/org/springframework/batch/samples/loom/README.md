## Virtual threads sample

### About

This sample shows how to use virtual threads (through a `VirtualThreadTaskExecutor`)
in the following scenarios:

* Launching jobs: `JobConfigurationForLaunchingJobsWithVirtualThreads`
* Running the steps of a job concurrently: `JobConfigurationForRunningConcurrentStepsWithVirtualThreads`
* Running a parallel flow of steps: `JobConfigurationForRunningParallelStepsWithVirtualThreads`
* Processing items asynchronously: `JobConfigurationForAsynchronousItemProcessingWithVirtualThreads`
* Running a partitioned step: `JobConfigurationForRunningPartitionedStepsWithVirtualThreads`
* Running a system command in a tasklet: `JobConfigurationForRunningSystemCommandTaskletsWithVirtualThreads`

### Run the sample

Each scenario has a test in `VirtualThreadsSupportFunctionalTests`. You can run
all of them from the command line as follows:

```
$>cd spring-batch-samples
$>../mvnw -Dtest=VirtualThreadsSupportFunctionalTests test
```

or a single one, for example:

```
$>../mvnw -Dtest=VirtualThreadsSupportFunctionalTests#testJobLaunchingWithVirtualThreads test
```
