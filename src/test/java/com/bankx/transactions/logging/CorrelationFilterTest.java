package com.bankx.transactions.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

class CorrelationFilterTest {
  private final CorrelationFilter filter = new CorrelationFilter();

  @Test
  void keepsIncomingHeader() {
    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/transactions")
            .header(CorrelationFilter.HEADER, "bootcamp-demo")
            .build());
    filter.filter(exchange, ex -> Mono.empty()).block();
    assertEquals("bootcamp-demo", exchange.getResponse().getHeaders().getFirst(CorrelationFilter.HEADER));
  }

  @Test
  void generatesIdWhenHeaderMissing() {
    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/transactions").build());
    filter.filter(exchange, ex -> Mono.empty()).block();
    assertNotNull(exchange.getResponse().getHeaders().getFirst(CorrelationFilter.HEADER));
  }

  @Test
  void generatesIdWhenHeaderBlank() {
    MockServerWebExchange exchange = MockServerWebExchange.from(
        MockServerHttpRequest.get("/api/transactions")
            .header(CorrelationFilter.HEADER, "  ")
            .build());
    filter.filter(exchange, ex -> Mono.empty()).block();
    String corr = exchange.getResponse().getHeaders().getFirst(CorrelationFilter.HEADER);
    assertNotNull(corr);
    assertFalse(corr.isBlank());
  }
}
