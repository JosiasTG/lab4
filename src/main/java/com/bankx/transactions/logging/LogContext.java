package com.bankx.transactions.logging;

import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/** Copies the Reactor correlation id into Log4j ThreadContext. */
@Component
public class LogContext {
  /**
   * Executes a publisher with corrId available for JSON logs.
   *
   * @param mono source publisher
   * @param <T> payload type
   * @return publisher that writes and clears MDC
   */
  public <T> Mono<T> withMdc(Mono<T> mono) {
    return Mono.deferContextual(ctx -> {
      String corr = ctx.getOrDefault(CorrelationFilter.CONTEXT_KEY, "na");
      ThreadContext.put(CorrelationFilter.CONTEXT_KEY, corr);
      return mono
          .doOnEach(signal -> ThreadContext.put(CorrelationFilter.CONTEXT_KEY, corr))
          .doFinally(sig -> ThreadContext.remove(CorrelationFilter.CONTEXT_KEY));
    });
  }
}
