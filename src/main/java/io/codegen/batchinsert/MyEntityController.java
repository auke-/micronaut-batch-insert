package io.codegen.batchinsert;

import io.micronaut.data.exceptions.DataAccessException;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;

import java.util.List;
import java.util.stream.IntStream;

@ExecuteOn(TaskExecutors.BLOCKING)
@Controller("/my-entities")
public class MyEntityController {

  protected final MyEntityRepository myEntityRepository;

  public MyEntityController(MyEntityRepository myEntityRepository) {
    this.myEntityRepository = myEntityRepository;
  }

  @Post("/insert-bulk/{count}")
  public void insertBulk(@PathVariable int count) {
    try {
      List<MyEntity> myEntities =
          IntStream.range(0, count).mapToObj(i -> new MyEntity(0L, "name-" + i)).toList();

      myEntityRepository.insertAll(myEntities);
    } catch (DataAccessException e) {
      throw new HttpStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }
  }

  @Post("/save-bulk/{count}")
  public List<MyEntity> saveBulk(@PathVariable int count) {
    try {
      List<MyEntity> myEntities =
          IntStream.range(0, count).mapToObj(i -> new MyEntity(0L, "name-" + i)).toList();

      return myEntityRepository.saveAll(myEntities);
    } catch (DataAccessException e) {
      throw new HttpStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }
  }
}
