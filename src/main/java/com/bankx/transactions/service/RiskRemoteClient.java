package com.bankx.transactions.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/** Remote risk client with retry, timeout, circuit breaker and legacy fallback. */
@Service
public class RiskRemoteClient {
  private static final Logger LOG = LoggerFactory.getLogger(RiskRemoteClient.class);
  private final WebClient riskWebClient;
  private final RiskService legacy;
  private final Environment environment;
  private final boolean fail;
  private final long delayMs;

  /**
   * Creates the remote risk client.
   *
   * @param riskWebClient HTTP client
   * @param legacy legacy JPA risk service
   * @param environment Spring environment
   * @param fail whether the mock should fail
   * @param delayMs mock latency
   */
  public RiskRemoteClient(
      WebClient riskWebClient,
      RiskService legacy,
      Environment environment,
      @Value("${bankx.risk.fail:false}") boolean fail,
      @Value("${bankx.risk.delay-ms:200}") long delayMs) {
    this.riskWebClient = riskWebClient;
    this.legacy = legacy;
    this.environment = environment;
    this.fail = fail;
    this.delayMs = delayMs;
  }

  /**
   * Asks the remote mock if the movement is allowed.
   *
   * @param currency account currency
   * @param type CREDIT or DEBIT
   * @param amount movement amount
   * @return remote decision
   */
  @TimeLimiter(name = "riskClient")
  @Retry(name = "riskClient")
  @CircuitBreaker(name = "riskClient", fallbackMethod = "fallback")
  public Mono<Boolean> isAllowed(String currency, String type, BigDecimal amount) {
    return riskWebClient.get()
        .uri(environment.getProperty("bankx.risk.base-url", "http://localhost:8084")
            + "/mock/risk/allow"
            + "?currency={currency}&type={type}&amount={amount}&fail={fail}&delayMs={delayMs}",
            currency, type, amount, fail, delayMs)
        .retrieve()
        .bodyToMono(Boolean.class);
  }

  /**
   * Falls back to the legacy H2 rule when the remote client fails.
   *
   * @param currency account currency
   * @param type CREDIT or DEBIT
   * @param amount movement amount
   * @param ex failure that triggered the fallback
   * @return legacy decision
   */
  public Mono<Boolean> fallback(String currency, String type, BigDecimal amount, Throwable ex) {
    LOG.warn("risk_fallback", ex);
    return legacy.isAllowed(currency, type, amount);
  }
}
