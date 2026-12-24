package com.bankx.transactions.service;

import com.bankx.transactions.entity.RiskRule;
import com.bankx.transactions.repository.RiskRuleRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/** Legacy risk evaluation using blocking JPA on boundedElastic. */
@Service
@RequiredArgsConstructor
public class RiskService {
  private final RiskRuleRepository riskRepo;

  /**
   * Checks whether a movement is allowed by the H2 rule.
   *
   * @param currency account currency
   * @param type CREDIT or DEBIT
   * @param amount movement amount
   * @return true when the movement is allowed
   */
  public Mono<Boolean> isAllowed(String currency, String type, BigDecimal amount) {
    return Mono.fromCallable(() ->
            riskRepo.findFirstByCurrency(currency)
                .map(RiskRule::getMaxDebitPerTx)
                .orElse(BigDecimal.ZERO))
        .subscribeOn(Schedulers.boundedElastic())
        .map(max -> {
          if ("DEBIT".equalsIgnoreCase(type)) {
            return amount.compareTo(max) <= 0;
          }
          return true;
        });
  }
}
