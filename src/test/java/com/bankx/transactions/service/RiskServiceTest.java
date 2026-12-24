package com.bankx.transactions.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

@SpringBootTest
@ActiveProfiles("test")
class RiskServiceTest {
    @Autowired
    RiskService riskService;

    @Test
    void allowsDebitUnderLimit() {
        StepVerifier.create(riskService.isAllowed("PEN", "DEBIT", new BigDecimal("100")))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void rejectsDebitOverLimit() {
        StepVerifier.create(riskService.isAllowed("PEN", "DEBIT", new BigDecimal("2000")))
                .expectNext(false)
                .verifyComplete();
    }
}
