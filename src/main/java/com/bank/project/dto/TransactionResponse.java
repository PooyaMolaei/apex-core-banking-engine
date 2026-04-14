package com.bank.project.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionResponse(UUID transactionId,
                                  String type,
                                  String status,
                                  BigDecimal amount) {
}
