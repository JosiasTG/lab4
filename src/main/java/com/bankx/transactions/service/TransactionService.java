package com.bankx.transactions.service;

import com.bankx.transactions.dto.CreateTxRequest;
import com.bankx.transactions.exception.BusinessException;
import com.bankx.transactions.logging.LogContext;
import com.bankx.transactions.model.Account;
import com.bankx.transactions.model.Transaction;
import com.bankx.transactions.repository.AccountRepository;
import com.bankx.transactions.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

/** Creates, lists and streams account movements. */
@Service
@RequiredArgsConstructor
public class TransactionService {
  private static final Logger LOG = LoggerFactory.getLogger(TransactionService.class);
  private final AccountRepository accountRepo;
  private final TransactionRepository txRepo;
  private final RiskRemoteClient riskRemoteClient;
  private final Sinks.Many<Transaction> txSink;
  private final LogContext logContext;

  /**
   * Creates a transaction after risk and funds checks.
   *
   * @param req create request
   * @return persisted transaction
   */
  public Mono<Transaction> create(CreateTxRequest req) {
    Mono<Transaction> flow = Mono.defer(() -> {
      LOG.debug("Creating tx account={} type={} amount={}",
          req.getAccountNumber(), req.getType(), req.getAmount());
      return accountRepo.findByNumber(req.getAccountNumber())
          .switchIfEmpty(Mono.error(new BusinessException("account_not_found")))
          .flatMap(acc -> validateAndApply(acc, req))
          .onErrorMap(IllegalStateException.class, e -> new BusinessException(e.getMessage()));
    });
    return logContext.withMdc(flow)
        .doOnSuccess(tx -> {
          if (tx != null) {
            LOG.info("tx_created account={} amount={}", req.getAccountNumber(), req.getAmount());
          }
        });
  }

  private Mono<Transaction> validateAndApply(Account acc, CreateTxRequest req) {
    String type = req.getType().toUpperCase();
    BigDecimal amount = req.getAmount();
    return riskRemoteClient.isAllowed(acc.getCurrency(), type, amount)
        .flatMap(allowed -> {
          if (!allowed) {
            return Mono.error(new BusinessException("risk_rejected"));
          }
          if ("DEBIT".equals(type) && acc.getBalance().compareTo(amount) < 0) {
            return Mono.error(new BusinessException("insufficient_funds"));
          }
          return Mono.just(acc).publishOn(Schedulers.parallel())
              .map(account -> updateBalance(account, type, amount))
              .flatMap(accountRepo::save)
              .flatMap(saved -> txRepo.save(Transaction.builder()
                  .accountId(saved.getId())
                  .type(type)
                  .amount(amount)
                  .timestamp(Instant.now())
                  .status("OK")
                  .build()))
              .doOnNext(txSink::tryEmitNext);
        });
  }

  private Account updateBalance(Account account, String type, BigDecimal amount) {
    BigDecimal newBal = "DEBIT".equals(type)
        ? account.getBalance().subtract(amount)
        : account.getBalance().add(amount);
    account.setBalance(newBal);
    return account;
  }

  /**
   * Lists transactions for an account number.
   *
   * @param accountNumber business account number
   * @return movements newest first
   */
  public Flux<Transaction> byAccount(String accountNumber) {
    return accountRepo.findByNumber(accountNumber)
        .switchIfEmpty(Mono.error(new BusinessException("account_not_found")))
        .flatMapMany(acc -> txRepo.findByAccountIdOrderByTimestampDesc(acc.getId()));
  }

  /**
   * Streams newly created transactions.
   *
   * @return SSE events
   */
  public Flux<ServerSentEvent<Transaction>> stream() {
    return txSink.asFlux()
        .map(tx -> ServerSentEvent.builder(tx).event("transaction").build());
  }
}
