package com.ufcirj.shop.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

public class HttpException extends RuntimeException {

  private HttpStatus status;
  private List<String> errors;

  public HttpException(HttpStatus status, String... errors) {
    super();

    this.status = status;
    this.errors = List.of(errors);
  }

  public HttpStatus getStatus() {
    return status;
  }

  public List<String> getErrors() {
    return errors;
  }
}
