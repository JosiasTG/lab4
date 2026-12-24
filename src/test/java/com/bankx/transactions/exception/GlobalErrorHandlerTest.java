package com.bankx.transactions.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;

class GlobalErrorHandlerTest {
  private final GlobalErrorHandler handler = new GlobalErrorHandler();

  @Test
  void handlesBusinessError() {
    ResponseEntity<?> response = handler.handleBiz(new BusinessException("risk_rejected")).block();
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  @Test
  void handlesBadInput() {
    ResponseEntity<?> response = handler.handleBadInput(new ServerWebInputException("bad")).block();
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
  }

  @Test
  void handlesStatusWithReason() {
    ResponseEntity<?> response = handler.handleStatus(
        new ResponseStatusException(HttpStatus.NOT_FOUND, "missing")).block();
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
  }

  @Test
  void handlesStatusWithoutReason() {
    ResponseEntity<?> response = handler.handleStatus(
        new ResponseStatusException(HttpStatus.CONFLICT)).block();
    assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
  }

  @Test
  void handlesUnexpectedError() {
    ResponseEntity<?> response = handler.handleGen(new RuntimeException("boom")).block();
    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
  }
}
