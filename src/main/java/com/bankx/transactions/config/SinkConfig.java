package com.bankx.transactions.config;

import com.bankx.transactions.model.Transaction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Sinks;

/** Creates the multicast sink used by the SSE stream. */
@Configuration
public class SinkConfig {
  /** Builds a hot sink that survives client disconnects. */
  @Bean
  public Sinks.Many<Transaction> txSink() {
    return Sinks.many().multicast().onBackpressureBuffer(256, false);
  }
}
