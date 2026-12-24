package com.bankx.transactions.controller;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.FluxExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class TransactionApiTest {
  @Autowired
  WebTestClient client;

  @Test
  void createDebitOk() {
    client.post().uri("/api/transactions")
        .contentType(MediaType.APPLICATION_JSON)
        .header("X-Correlation-Id", "bootcamp-demo")
        .bodyValue("""
            {"accountNumber":"001-0001","type":"DEBIT","amount":100}
            """)
        .exchange()
        .expectStatus().isCreated()
        .expectHeader().valueEquals("X-Correlation-Id", "bootcamp-demo")
        .expectBody()
        .jsonPath("$.status").isEqualTo("OK");
  }

  @Test
  void createDebitRiskRejected() {
    client.post().uri("/api/transactions")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue("""
            {"accountNumber":"001-0001","type":"DEBIT","amount":2000}
            """)
        .exchange()
        .expectStatus().isBadRequest()
        .expectBody()
        .jsonPath("$.error").isEqualTo("risk_rejected");
  }

  @Test
  void createDebitInsufficientFunds() {
    client.post().uri("/api/transactions")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue("""
            {"accountNumber":"001-0002","type":"DEBIT","amount":900}
            """)
        .exchange()
        .expectStatus().isBadRequest()
        .expectBody()
        .jsonPath("$.error").isEqualTo("insufficient_funds");
  }

  @Test
  void createUnknownAccount() {
    client.post().uri("/api/transactions")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue("""
            {"accountNumber":"001-9999","type":"DEBIT","amount":10}
            """)
        .exchange()
        .expectStatus().isBadRequest()
        .expectBody()
        .jsonPath("$.error").isEqualTo("account_not_found");
  }

  @Test
  void createInvalidRequest() {
    client.post().uri("/api/transactions")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue("""
            {"accountNumber":"","type":"DEBIT","amount":0}
            """)
        .exchange()
        .expectStatus().isBadRequest()
        .expectBody()
        .jsonPath("$.error").isEqualTo("invalid_request");
  }

  @Test
  void listTransactions() {
    client.get().uri("/api/transactions?accountNumber=001-0001")
        .exchange()
        .expectStatus().isOk();
  }

  @Test
  void streamEndpointIsAvailable() {
    FluxExchangeResult<String> result = client.get().uri("/api/stream/transactions")
        .accept(MediaType.TEXT_EVENT_STREAM)
        .exchange()
        .expectStatus().isOk()
        .returnResult(String.class);
    result.getResponseBody().take(Duration.ofMillis(100)).onErrorResume(ex -> reactor.core.publisher.Flux.empty())
        .blockLast(Duration.ofSeconds(1));
  }

  @Test
  void mockRiskAllowAndReject() {
    client.get().uri("/mock/risk/allow?currency=PEN&type=DEBIT&amount=100")
        .exchange()
        .expectStatus().isOk()
        .expectBody(Boolean.class).isEqualTo(true);

    client.get().uri("/mock/risk/allow?currency=PEN&type=DEBIT&amount=1300")
        .exchange()
        .expectStatus().isOk()
        .expectBody(Boolean.class).isEqualTo(false);
  }
}
