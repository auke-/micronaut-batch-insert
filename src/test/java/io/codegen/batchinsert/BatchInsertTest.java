package io.codegen.batchinsert;

import io.micronaut.core.type.Argument;
import io.micronaut.data.runtime.operations.internal.sql.AbstractSqlRepositoryOperations;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MicronautTest()
class BatchInsertTest {

  private static final int NUMBER_OF_ENTITIES = 100;

  @Inject
  @Client("/")
  HttpClient client;

  @Inject MariaDBRepository mariaDBRepository;
  @Inject MySQLRepository mySQLRepository;

  @Inject
  @AfterEach
  void tearDown() {
    mariaDBRepository.deleteAll();
    mySQLRepository.deleteAll();
  }

  @Test
  void testSaveOneByOneMariaDB() {
    testSaveOneByOne("mariadb");
  }

  @Test
  void testSaveOneByOneMySQL() {
    testSaveOneByOne("mysql");
  }

  @Test
  void testSaveBulkMariaDB() {
    testSaveBulk("mariadb");
  }

  @Test
  void testSaveBulkMySQL() {
    testSaveBulk("mysql");
  }

  private void testSaveOneByOne(String db) {
    // Disable batch inserts.
    // (manually altered AbstractSqlRepositoryOperations which is used by
    // DefaultJdbcRepositoryOperations in order to influence the batch insertion behavior).
    AbstractSqlRepositoryOperations.ALLOW_BATCH_INSERT.set(false);

    double numberOfLogbackEvents = saveBulkAndGetNumberOfLogbackEvents(db, NUMBER_OF_ENTITIES);

    // Each insert yields 2 log event (io.micronaut.data.query - Binding parameter ... and
    // io.micronaut.data.query - Executing SQL query ...) so 100 entries give us 200 log events
    // (plus some extra for unrelated events).
    assertTrue(
        numberOfLogbackEvents >= (NUMBER_OF_ENTITIES * 2)
            && numberOfLogbackEvents <= ((NUMBER_OF_ENTITIES * 2) + 10),
        "Expected around "
            + (NUMBER_OF_ENTITIES * 2)
            + " logback events to be created for db "
            + db);
  }

  private void testSaveBulk(String db) {
    // Enable batch inserts.
    // (manually altered AbstractSqlRepositoryOperations which is used by
    // DefaultJdbcRepositoryOperations in order to influence the batch insertion behavior).
    AbstractSqlRepositoryOperations.ALLOW_BATCH_INSERT.set(true);

    double numberOfLogbackEvents = saveBulkAndGetNumberOfLogbackEvents(db, NUMBER_OF_ENTITIES);

    // Each insert yields 1 log event (io.micronaut.data.query - Binding parameter ...),
    // plus one event for the query (io.micronaut.data.query - Executing SQL query ...)
    // so 100 entries give us only 101 log events (plus some extra for unrelated events).
    assertTrue(
        numberOfLogbackEvents >= (NUMBER_OF_ENTITIES + 1)
            && numberOfLogbackEvents <= (NUMBER_OF_ENTITIES + 10),
        "Expected around "
            + (NUMBER_OF_ENTITIES + 1)
            + " logback events to be created for db "
            + db);
  }

  private double saveBulkAndGetNumberOfLogbackEvents(String db, int count) {
    double initialLogbackEventCount = getLogbackEventCount();

    HttpRequest<?> request = HttpRequest.POST("/my-entities/save-bulk-" + db + "/" + count, "{}}");

    List<MyEntity> response =
        client.toBlocking().retrieve(request, Argument.listOf(MyEntity.class));

    assertEquals(count, response.size());
    assertNotEquals(0L, response.getLast().id(), "Last id is not set");

    double finalLogbackEventCount = getLogbackEventCount();

    return finalLogbackEventCount - initialLogbackEventCount;
  }

  @SuppressWarnings("unchecked")
  private double getLogbackEventCount() {
    Map<String, Object> logbackEventMetrics =
        client
            .toBlocking()
            .retrieve(
                HttpRequest.GET("/metrics/logback.events"),
                Argument.mapOf(String.class, Object.class));

    return (Double)
        ((List<Map<String, Object>>) logbackEventMetrics.get("measurements"))
            .stream()
                .filter(item -> "COUNT".equals(item.get("statistic")))
                .findFirst()
                .orElseThrow()
                .get("value");
  }
}
