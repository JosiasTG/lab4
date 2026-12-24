package com.bankx.transactions;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point for the BankX transactions service. */
@SpringBootApplication
public class TransactionsServiceApplication {

  /**
   * Starts the reactive application.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    SpringApplication.run(TransactionsServiceApplication.class, args);
  }
}
