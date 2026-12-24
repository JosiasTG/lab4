package com.bankx.transactions.repository;

import com.bankx.transactions.entity.RiskRule;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Blocking JPA repository for legacy risk rules. */
public interface RiskRuleRepository extends JpaRepository<RiskRule, Long> {
  /**
   * Finds the first rule for a currency.
   *
   * @param currency account currency
   * @return the matching rule, if any
   */
  Optional<RiskRule> findFirstByCurrency(String currency);
}
