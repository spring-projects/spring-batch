# AMQP sample Job

## About

This sample shows the use of Spring Batch to write to an `AmqpItemWriter`.
The `AmqpItemReader` and Writer were contributed by Chris Schaefer.
It is modeled after the `JmsItemReader` / Writer implementations, which
are popular models for remote chunking. It leverages the `AmqpTemplate`.

## Run the sample

The sample needs [Docker](https://www.docker.com): the test starts a RabbitMQ
container with [Testcontainers](https://testcontainers.com), so there is no need
to install or start RabbitMQ, nor to launch the `AmqpMessageProducer` first.
If Docker is not available, the tests are skipped.

You can run the sample from the command line as follows:

```
$>cd spring-batch-samples
# Launch the test using the XML configuration
$>../mvnw -Dtest=AmqpJobFunctionalTests#testLaunchJobWithXmlConfig test
# Launch the test using the Java configuration
$>../mvnw -Dtest=AmqpJobFunctionalTests#testLaunchJobWithJavaConfig test
```
