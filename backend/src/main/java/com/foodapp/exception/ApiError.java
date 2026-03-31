package com.foodapp.exception;

import java.time.Instant;
import java.util.Map;

public class ApiError {
  private final int status;
  private final String message;
  private final String path;
  private final String timestamp;
  private final Map<String, String> fieldErrors;

  public ApiError(int status, String message, String path, Map<String, String> fieldErrors) {
    this.status = status;
    this.message = message;
    this.path = path;
    this.timestamp = Instant.now().toString();
    this.fieldErrors = fieldErrors;
  }

  public int getStatus() {
    return status;
  }

  public String getMessage() {
    return message;
  }

  public String getPath() {
    return path;
  }

  public String getTimestamp() {
    return timestamp;
  }

  public Map<String, String> getFieldErrors() {
    return fieldErrors;
  }
}

