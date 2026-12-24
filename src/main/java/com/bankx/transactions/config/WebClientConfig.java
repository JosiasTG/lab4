package com.bankx.transactions.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/** WebClient used to call the mock risk API. */
@Configuration
public class WebClientConfig {
  /**
   * Builds a generic WebClient. The risk base URL is resolved per request
   * so random test ports can be applied after the server starts.
   */
  @Bean
  public WebClient riskWebClient() {
    return WebClient.builder().build();
  }
}
