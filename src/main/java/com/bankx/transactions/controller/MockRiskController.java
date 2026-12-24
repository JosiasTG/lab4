package com.bankx.transactions.controller;

import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/** Local mock of the remote risk service. */
@RestController
@RequestMapping("/mock/risk")
public class MockRiskController {
  /**
   * Evaluates a debit against a fixed mock limit.
   *
   * @param currency account currency
   * @param type CREDIT or DEBIT
   * @param amount movement amount
   * @param fail when true, simulates a remote outage
   * @param delayMs artificial latency
   * @return whether the movement is allowed
   */
  @GetMapping("/allow")
  public Mono<Boolean> allow(
      @RequestParam String currency,
      @RequestParam String type,
      @RequestParam BigDecimal amount,
      @RequestParam(defaultValue = "false") boolean fail,
      @RequestParam(defaultValue = "0") long delayMs) {
    if (fail) {
      return Mono.error(new IllegalStateException("risk_down"));
    }
    boolean allowed = !("DEBIT".equalsIgnoreCase(type)
        && amount.compareTo(new BigDecimal("1200")) > 0);
    return Mono.just(allowed)
        .delayElement(Duration.ofMillis(delayMs))
        .doOnNext(decision -> {
          if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("currency_required");
          }
        });
  }
}
