package com.bankx.transactions.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bankx.transactions.dto.CreateTxRequest;
import com.bankx.transactions.entity.RiskRule;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class DomainModelTest {
  @Test
  void accountBuilderAndAccessors() {
    Account account = Account.builder()
        .id("1")
        .number("001-0001")
        .holderName("Ana")
        .currency("PEN")
        .balance(new BigDecimal("10"))
        .build();
    account.setBalance(new BigDecimal("8"));
    assertEquals("001-0001", account.getNumber());
    assertEquals(new BigDecimal("8"), account.getBalance());
  }

  @Test
  void transactionBuilderAndAccessors() {
    Transaction tx = Transaction.builder()
        .id("t1")
        .accountId("1")
        .type("DEBIT")
        .amount(new BigDecimal("5"))
        .timestamp(Instant.parse("2026-01-01T00:00:00Z"))
        .status("OK")
        .reason(null)
        .build();
    assertEquals("OK", tx.getStatus());
  }

  @Test
  void riskRuleAndRequestAccessors() {
    RiskRule rule = RiskRule.builder()
        .id(1L)
        .currency("PEN")
        .maxDebitPerTx(new BigDecimal("1500"))
        .build();
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber("001-0001");
    req.setType("DEBIT");
    req.setAmount(new BigDecimal("10"));
    assertEquals("PEN", rule.getCurrency());
    assertEquals("DEBIT", req.getType());
  }
}
