package com.bankx.transactions.exception;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

/** Maps exceptions to a consistent JSON error body. */
@RestControllerAdvice
public class GlobalErrorHandler {
  private static final Logger LOG = LoggerFactory.getLogger(GlobalErrorHandler.class);
  private static final String ERROR_KEY = "error";

  /**
   * Handles business errors.
   *
   * @param ex business exception
   * @return 400 response
   */
  @ExceptionHandler(BusinessException.class)
  public Mono<ResponseEntity<Map<String, Object>>> handleBiz(BusinessException ex) {
    LOG.debug("Business error {}", ex.getMessage());
    return Mono.just(ResponseEntity.badRequest().body(Map.of(ERROR_KEY, ex.getMessage())));
  }

  /**
   * Handles bean validation errors.
   *
   * @param ex validation exception
   * @return 400 response
   */
  @ExceptionHandler(WebExchangeBindException.class)
  public Mono<ResponseEntity<Map<String, Object>>> handleValidation(WebExchangeBindException ex) {
    LOG.debug("Validation error {}", ex.getReason());
    return Mono.just(ResponseEntity.badRequest().body(Map.of(ERROR_KEY, "invalid_request")));
  }

  /**
   * Handles malformed input.
   *
   * @param ex input exception
   * @return 400 response
   */
  @ExceptionHandler(ServerWebInputException.class)
  public Mono<ResponseEntity<Map<String, Object>>> handleBadInput(ServerWebInputException ex) {
    LOG.debug("Bad input {}", ex.getReason());
    return Mono.just(ResponseEntity.badRequest().body(Map.of(ERROR_KEY, "invalid_request")));
  }

  /**
   * Handles status exceptions.
   *
   * @param ex status exception
   * @return response with the original status
   */
  @ExceptionHandler(ResponseStatusException.class)
  public Mono<ResponseEntity<Map<String, Object>>> handleStatus(ResponseStatusException ex) {
    String error = ex.getReason() != null ? ex.getReason() : "request_failed";
    return Mono.just(ResponseEntity.status(ex.getStatusCode()).body(Map.of(ERROR_KEY, error)));
  }

  /**
   * Handles unexpected errors.
   *
   * @param ex unexpected exception
   * @return 500 response
   */
  @ExceptionHandler(Exception.class)
  public Mono<ResponseEntity<Map<String, Object>>> handleGen(Exception ex) {
    LOG.error("Unhandled error", ex);
    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(Map.of(ERROR_KEY, "internal_error")));
  }
}
