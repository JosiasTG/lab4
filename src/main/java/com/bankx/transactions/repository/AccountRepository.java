package com.bankx.transactions.repository;

import com.bankx.transactions.model.Account;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Mono;

/** Reactive repository for accounts. */
public interface AccountRepository extends ReactiveMongoRepository<Account, String> {
  /**
   * Finds an account by its business number.
   *
   * @param number account number
   * @return the matching account, if any
   */
  Mono<Account> findByNumber(String number);
}
