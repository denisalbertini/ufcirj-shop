package com.ufcirj.shop.domain.user;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("users")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @PostMapping("login")
  @ResponseStatus(code = HttpStatus.NO_CONTENT)
  public void login(@RequestBody @Valid UserLoginData userLoginData) {
    this.userService.login(userLoginData.identifier(), userLoginData.password());
  }

  @PostMapping("logout")
  @ResponseStatus(code = HttpStatus.NO_CONTENT)
  public void logout() {
    this.userService.logout();
  }

  @GetMapping("active")
  public User getActiveUser() {
    return this.userService.getActiveUser();
  }
}
