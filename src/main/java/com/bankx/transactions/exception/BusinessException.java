package com.bankx.transactions.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Business error mapped to HTTP 400. */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {
  /**
   * Creates a business exception.
   *
   * @param message stable error code
   */
  public BusinessException(String message) {
    super(message);
  }
}
