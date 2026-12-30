## Validation sample

### About

This sample shows how to validate items with a `BeanValidatingItemProcessor`.
The job reads two `Person` items, one valid (`foo`) and one with an empty name,
which violates the bean validation constraints of the `Person` class. The
processor is configured to filter invalid items instead of failing the step, so
only the valid item reaches the writer.

### Run the sample

You can run the sample from the command line as follows:

```
$>cd spring-batch-samples
$>../mvnw -Dtest=ValidationSampleFunctionalTests#testItemValidation test
```

The test checks that the job completes and that only the item named `foo` has
been written.
