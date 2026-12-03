package com.ufcirj.shop.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.ufcirj.shop.domain.user.User;
import com.ufcirj.shop.domain.user.UserMessages;
import com.ufcirj.shop.domain.user.UserRepository;
import com.ufcirj.shop.domain.user.UserService;
import com.ufcirj.shop.exception.HttpException;

@SpringBootTest
@Testcontainers
@Sql(scripts = "/sql/user_test_data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
public class UserServiceIntegrationTest {

  @Container
  @ServiceConnection
  private static final PostgreSQLContainer postgres = new PostgreSQLContainer(
      DockerImageName.parse("postgres:18-alpine"));

  @Container
  @ServiceConnection
  @SuppressWarnings("resource")
  private static final GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:8.12-alpine"))
      .withExposedPorts(6379);

  @Autowired
  UserService userService;

  @Autowired
  UserRepository userRepository;

  @Autowired
  RedisConnectionFactory redisConnectionFactory;

  @BeforeEach
  void cleanUpBetweenTests() {
    redisConnectionFactory.getConnection().serverCommands().flushAll();
  }

  @Test
  void itShouldThrowWhenTryingToLoginWithUserAlreadyLoggedIn() {
    String registration = "1111111GSIS";
    String password = "student";
    userService.login(registration, password);

    HttpException e = assertThrows(
        HttpException.class,
        () -> userService.login(registration, password));

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(UserMessages.LOGGED_IN_ALREADY), e.getErrors());
  }

  @Test
  void itShouldNotLoginWithInvalidRegistration() {
    String registration = "wrong";
    String password = "student";

    HttpException e = assertThrows(
        HttpException.class,
        () -> userService.login(registration, password));

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(UserMessages.INVALID_CREDENTIALS), e.getErrors());
  }

  @Test
  void itShouldNotLoginWithInvalidEmail() {
    String email = "wrong";
    String password = "student";

    HttpException e = assertThrows(
        HttpException.class,
        () -> userService.login(email, password));

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(UserMessages.INVALID_CREDENTIALS), e.getErrors());
  }

  @Test
  void itShouldNotLoginWithInvalidPassword() {
    String email = "student@ufci-rj.br";
    String password = "wrong";

    HttpException e = assertThrows(
        HttpException.class,
        () -> userService.login(email, password));

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(UserMessages.INVALID_CREDENTIALS), e.getErrors());
  }

  @Test
  void itShouldLoginWithRegistration() {
    String registration = "1111111GSIS";
    String password = "student";

    userService.login(registration, password);
    User user = userService.getActiveUser();

    assertEquals(registration, user.getRegistration());
  }

  @Test
  void itShouldLoginWithEmail() {
    String email = "student@ufci-rj.br";
    String password = "student";

    userService.login(email, password);
    User user = userService.getActiveUser();

    assertEquals(email, user.getEmail());
  }

  @Test
  void itShouldThrowWhenTryingToLogoutWithNoActiveUser() {
    HttpException e = assertThrows(
        HttpException.class,
        () -> userService.logout());

    assertEquals(HttpStatus.BAD_REQUEST, e.getStatus());
    assertEquals(List.of(UserMessages.NO_USER_LOGGED_IN), e.getErrors());
  }

  @Test
  void itShouldLogoutAnActiveUser() {
    String registration = "1111111GSIS";
    String password = "student";
    userService.login(registration, password);

    userService.logout();
    Long redisDbSize = redisConnectionFactory.getConnection().serverCommands().dbSize();

    assertEquals(0, redisDbSize);
  }

  @Test
  void itShouldThrowWhenTryingToGetTheActiveUserButThereIsNone() {
    HttpException e = assertThrows(
        HttpException.class,
        () -> userService.getActiveUser());

    assertEquals(HttpStatus.NOT_FOUND, e.getStatus());
    assertEquals(List.of(UserMessages.NO_USER_LOGGED_IN), e.getErrors());
  }

  @Test
  void itShouldGetTheActiveUser() {
    String registration = "1111111GSIS";
    String password = "student";
    userService.login(registration, password);

    User user = userService.getActiveUser();

    assertEquals(registration, user.getRegistration());
  }
}
