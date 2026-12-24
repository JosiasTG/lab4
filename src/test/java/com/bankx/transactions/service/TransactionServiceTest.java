package com.bankx.transactions.service;

import com.bankx.transactions.dto.CreateTxRequest;
import com.bankx.transactions.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class TransactionServiceTest {
    @Autowired
    TransactionService service;

    @Test
    void debitOk() {
        CreateTxRequest req = new CreateTxRequest();
        req.setAccountNumber("001-0001");
        req.setType("DEBIT");
        req.setAmount(new BigDecimal("100"));

        StepVerifier.create(service.create(req))
                .assertNext(tx -> assertEquals("OK", tx.getStatus()))
                .verifyComplete();
    }

    @Test
    void debitRejectedByRisk() {
        CreateTxRequest req = new CreateTxRequest();
        req.setAccountNumber("001-0001");
        req.setType("DEBIT");
        req.setAmount(new BigDecimal("2000"));

        StepVerifier.create(service.create(req))
                .expectErrorMatches(ex -> ex instanceof BusinessException
                        && "risk_rejected".equals(ex.getMessage()))
                .verify();
    }

    @Test
    void debitRejectedByInsufficientFunds() {
        CreateTxRequest req = new CreateTxRequest();
        req.setAccountNumber("001-0002");
        req.setType("DEBIT");
        req.setAmount(new BigDecimal("900"));

        StepVerifier.create(service.create(req))
                .expectErrorMatches(ex -> ex instanceof BusinessException
                        && "insufficient_funds".equals(ex.getMessage()))
                .verify();
    }
}
