package com.bankx.transactions.controller;

import com.bankx.transactions.dto.CreateTxRequest;
import com.bankx.transactions.model.Transaction;
import com.bankx.transactions.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Reactive HTTP API for transactions. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransactionController {
  private final TransactionService service;

  /**
   * Creates a transaction.
   *
   * @param req validated request
   * @return created transaction
   */
  @PostMapping("/transactions")
  public Mono<ResponseEntity<Transaction>> create(@Valid @RequestBody CreateTxRequest req) {
    return service.create(req).map(tx -> ResponseEntity.status(HttpStatus.CREATED).body(tx));
  }

  /**
   * Lists transactions for an account.
   *
   * @param accountNumber business account number
   * @return matching movements
   */
  @GetMapping("/transactions")
  public Flux<Transaction> list(@RequestParam String accountNumber) {
    return service.byAccount(accountNumber);
  }

  /**
   * Opens the SSE stream of transactions.
   *
   * @return live transaction events
   */
  @GetMapping(value = "/stream/transactions", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public Flux<ServerSentEvent<Transaction>> stream() {
    return service.stream();
  }
}
