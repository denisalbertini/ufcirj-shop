package com.ufcirj.shop.exception;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.persistence.EntityNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(HttpException.class)
  public ResponseEntity<ErrorResponse> handleHttpException(HttpException e) {
    ErrorResponse response = new ErrorResponse(e.getStatus(), e.getErrors());

    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException e) {
    List<String> errors =
        e
      .getBindingResult()
      .getAllErrors()
      .stream()
      .map(ObjectError::getDefaultMessage)
      .toList();

    ErrorResponse response = new ErrorResponse(HttpStatus.BAD_REQUEST, errors);

    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @ExceptionHandler(EntityNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException e) {
    ErrorResponse response = new ErrorResponse(HttpStatus.NOT_FOUND, List.of(e.getMessage()));

    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleEverythingElse(Exception e) {
    e.printStackTrace();

    ErrorResponse response =
        new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, List.of(e.getMessage()));

    return ResponseEntity.status(response.getStatus()).body(response);
  }
}
