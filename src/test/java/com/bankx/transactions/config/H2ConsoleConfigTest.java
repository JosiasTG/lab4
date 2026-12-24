package com.bankx.transactions.config;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

class H2ConsoleConfigTest {
  @Test
  void startAndStopConsole() {
    H2ConsoleConfig config = new H2ConsoleConfig("18082");
    assertDoesNotThrow(() -> {
      config.start();
      config.start();
      config.stop();
      config.stop();
    });
  }

  @Test
  void startWarnsWhenPortIsInvalid() {
    H2ConsoleConfig config = new H2ConsoleConfig("not-a-port");
    assertDoesNotThrow(config::start);
  }
}
