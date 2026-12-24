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
        "server.port=18085",
        "bankx.risk.base-url=http://localhost:18085",
        "bankx.risk.fail=true",
        "bankx.risk.delay-ms=0",
        "resilience4j.retry.instances.riskClient.maxAttempts=1"
    })
@ActiveProfiles("test")
class RiskRemoteClientFallbackTest {
  @Autowired
  RiskRemoteClient client;

  @Test
  void fallsBackToLegacyWhenMockFails() {
    StepVerifier.create(client.isAllowed("PEN", "DEBIT", new BigDecimal("100")))
        .expectNext(true)
        .verifyComplete();
  }
}
