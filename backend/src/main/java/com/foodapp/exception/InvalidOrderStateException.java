package com.foodapp.exception;

import org.springframework.http.HttpStatus;

public class InvalidOrderStateException extends ApiException {
  public InvalidOrderStateException(String message) {
    super(HttpStatus.CONFLICT, message);
  }
}

