package io.codegen.batchinsert;

import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;
import java.util.List;

@JdbcRepository(dialect = Dialect.MYSQL, dataSource = "mariadb")
public interface MariaDBRepository extends CrudRepository<MyEntity, Long> {
  // This could be an alternative for supporting bulk inserts,
  // just insert them in bulk without returning the inserted entities.
  void insertAll(List<MyEntity> myEntities);
}
