package com.bankx.transactions.config;

import java.sql.SQLException;
import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;

/** Starts the standalone H2 console because WebFlux cannot host the servlet UI. */
@Configuration
@ConditionalOnProperty(
    name = "bankx.h2.console.enabled",
    havingValue = "true",
    matchIfMissing = true)
public class H2ConsoleConfig {
  private static final Logger LOG = LoggerFactory.getLogger(H2ConsoleConfig.class);
  private final String port;
  private Server webServer;

  /** Creates the console configuration. */
  public H2ConsoleConfig(@Value("${bankx.h2.console.port:8082}") String port) {
    this.port = port;
  }

  /** Starts the H2 web console if it is not already running. */
  @EventListener(ContextRefreshedEvent.class)
  public void start() {
    if (webServer != null) {
      return;
    }
    try {
      webServer = Server.createWebServer("-webPort", port, "-ifNotExists").start();
      LOG.info("H2 console available at http://localhost:{}", port);
    } catch (SQLException ex) {
      LOG.warn("H2 console not started on port {}: {}", port, ex.getMessage());
    }
  }

  /** Stops the H2 web console. */
  @EventListener(ContextClosedEvent.class)
  public void stop() {
    if (webServer != null) {
      webServer.stop();
      webServer = null;
    }
  }
}
