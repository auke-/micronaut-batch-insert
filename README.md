## Micronaut 5 MariaDB Batch insert reproducer

Reproducer project for [micronaut-data #3893](https://github.com/micronaut-projects/micronaut-data/issues/3893).

See [AbstractSqlRepositoryOperations.java#L599-L601](src/main/java/io/micronaut/data/runtime/operations/internal/sql/AbstractSqlRepositoryOperations.java#L599-L601)
and [AbstractSqlRepositoryOperations.java#L611-L615](src/main/java/io/micronaut/data/runtime/operations/internal/sql/AbstractSqlRepositoryOperations.java#L611-L615)
for the manual changes in order to influence the batch insert behavior for this reproducer.

See [BatchInsertTest](src/test/java/io/codegen/batchinsert/BatchInsertTest.java#L37-L70)
for the tests.
