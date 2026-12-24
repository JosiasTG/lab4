package com.bankx.transactions.logging;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/** Propagates or creates the correlation id for each request. */
@Component
public class CorrelationFilter implements WebFilter {
  static final String HEADER = "X-Correlation-Id";
  static final String CONTEXT_KEY = "corrId";

  /**
   * Stores the correlation id in the Reactor context and response header.
   *
   * @param exchange current exchange
   * @param chain remaining filter chain
   * @return completion signal
   */
  @Override
  public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
    String corr = Optional.ofNullable(exchange.getRequest().getHeaders().getFirst(HEADER))
        .filter(value -> !value.isBlank())
        .orElse(UUID.randomUUID().toString());
    exchange.getResponse().getHeaders().set(HEADER, corr);
    return chain.filter(exchange).contextWrite(ctx -> ctx.put(CONTEXT_KEY, corr));
  }
}
