package com.bankx.transactions.service;

import com.bankx.transactions.dto.CreateTxRequest;
import com.bankx.transactions.exception.BusinessException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class TransactionServiceTest {
  @Autowired
  TransactionService service;

  @Test
  void debitOk() {
    CreateTxRequest req = request("001-0001", "DEBIT", "100");
    StepVerifier.create(service.create(req))
        .assertNext(tx -> assertEquals("OK", tx.getStatus()))
        .verifyComplete();
  }

  @Test
  void creditOk() {
    CreateTxRequest req = request("001-0001", "CREDIT", "50");
    StepVerifier.create(service.create(req))
        .assertNext(tx -> assertEquals("CREDIT", tx.getType()))
        .verifyComplete();
  }

  @Test
  void debitRejectedByRisk() {
    CreateTxRequest req = request("001-0001", "DEBIT", "2000");
    StepVerifier.create(service.create(req))
        .expectErrorMatches(ex -> ex instanceof BusinessException
            && "risk_rejected".equals(ex.getMessage()))
        .verify();
  }

  @Test
  void debitRejectedByInsufficientFunds() {
    CreateTxRequest req = request("001-0002", "DEBIT", "900");
    StepVerifier.create(service.create(req))
        .expectErrorMatches(ex -> ex instanceof BusinessException
            && "insufficient_funds".equals(ex.getMessage()))
        .verify();
  }

  @Test
  void accountNotFound() {
    CreateTxRequest req = request("001-9999", "DEBIT", "10");
    StepVerifier.create(service.create(req))
        .expectErrorMatches(ex -> ex instanceof BusinessException
            && "account_not_found".equals(ex.getMessage()))
        .verify();
  }

  @Test
  void listByAccount() {
    StepVerifier.create(service.byAccount("001-0001"))
        .thenConsumeWhile(tx -> true)
        .verifyComplete();
  }

  @Test
  void listUnknownAccount() {
    StepVerifier.create(service.byAccount("001-9999"))
        .expectError(BusinessException.class)
        .verify();
  }

  private CreateTxRequest request(String account, String type, String amount) {
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber(account);
    req.setType(type);
    req.setAmount(new BigDecimal(amount));
    return req;
  }
}
