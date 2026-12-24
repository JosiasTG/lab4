package com.bankx.transactions.repository;

import com.bankx.transactions.model.Transaction;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

/** Reactive repository for transactions. */
public interface TransactionRepository extends ReactiveMongoRepository<Transaction, String> {
  /**
   * Lists movements for an account, newest first.
   *
   * @param accountId internal account id
   * @return matching transactions
   */
  Flux<Transaction> findByAccountIdOrderByTimestampDesc(String accountId);
}
