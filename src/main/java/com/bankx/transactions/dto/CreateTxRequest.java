package com.bankx.transactions.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

/** Request body used to create a transaction. */
@Data
public class CreateTxRequest {
  @NotBlank
  private String accountNumber;
  @NotBlank
  private String type;
  @NotNull
  @DecimalMin("0.01")
  private BigDecimal amount;
}
