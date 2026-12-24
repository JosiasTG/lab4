package com.bankx.transactions.seed;

import com.bankx.transactions.entity.RiskRule;
import com.bankx.transactions.model.Account;
import com.bankx.transactions.repository.AccountRepository;
import com.bankx.transactions.repository.RiskRuleRepository;
import com.bankx.transactions.repository.TransactionRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/** Loads demo risk rules and accounts at startup. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
  private final RiskRuleRepository riskRepo;
  private final AccountRepository accountRepo;
  private final TransactionRepository transactionRepo;

  /**
   * Recreates seed data.
   *
   * @param args startup arguments
   */
  @Override
  public void run(String... args) {
    riskRepo.deleteAll();
    riskRepo.save(RiskRule.builder().currency("PEN").maxDebitPerTx(new BigDecimal("1500")).build());
    riskRepo.save(RiskRule.builder().currency("USD").maxDebitPerTx(new BigDecimal("500")).build());

    transactionRepo.deleteAll()
        .then(accountRepo.deleteAll())
        .thenMany(Flux.just(
            Account.builder()
                .number("001-0001")
                .holderName("Ana Peru")
                .currency("PEN")
                .balance(new BigDecimal("2000"))
                .build(),
            Account.builder()
                .number("001-0002")
                .holderName("Luis Acuna")
                .currency("PEN")
                .balance(new BigDecimal("800"))
                .build()))
        .flatMap(accountRepo::save)
        .blockLast();
  }
}
