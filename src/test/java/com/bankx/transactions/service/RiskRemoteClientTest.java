package com.bankx.transactions.service;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.test.StepVerifier;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
    properties = {
        "server.port=18084",
        "bankx.risk.base-url=http://localhost:18084",
        "bankx.risk.fail=false",
        "bankx.risk.delay-ms=0"
    })
@ActiveProfiles("test")
class RiskRemoteClientTest {
  @Autowired
  RiskRemoteClient client;

  @Test
  void remoteAllowsDebitUnderMockLimit() {
    StepVerifier.create(client.isAllowed("PEN", "DEBIT", new BigDecimal("100")))
        .expectNext(true)
        .verifyComplete();
  }

  @Test
  void remoteRejectsDebitOverMockLimit() {
    StepVerifier.create(client.isAllowed("PEN", "DEBIT", new BigDecimal("1300")))
        .expectNext(false)
        .verifyComplete();
  }

  @Test
  void fallbackUsesLegacyWhenRemoteIsDown() {
    StepVerifier.create(client.fallback("PEN", "DEBIT", new BigDecimal("100"),
            new IllegalStateException("risk_down")))
        .expectNext(true)
        .verifyComplete();
  }
}
