package com.bankx.transactions.logging;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import reactor.util.context.Context;

class LogContextTest {
  private final LogContext logContext = new LogContext();

  @Test
  void withMdcUsesContextValue() {
    StepVerifier.create(logContext.withMdc(Mono.just("ok"))
            .contextWrite(Context.of(CorrelationFilter.CONTEXT_KEY, "bootcamp-demo")))
        .expectNext("ok")
        .verifyComplete();
  }

  @Test
  void withMdcDefaultsWhenMissing() {
    StepVerifier.create(logContext.withMdc(Mono.just("ok")))
        .expectNext("ok")
        .verifyComplete();
  }
}
