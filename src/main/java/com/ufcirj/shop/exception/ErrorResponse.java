package com.ufcirj.shop.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema
public class ErrorResponse {

  private HttpStatus status;
  private List<String> errors;

  public ErrorResponse(HttpStatus status, List<String> errors) {
    this.status = status;
    this.errors = errors;
  }

  public HttpStatus getStatus() {
    return status;
  }

  public List<String> getErrors() {
    return errors;
  }
}
