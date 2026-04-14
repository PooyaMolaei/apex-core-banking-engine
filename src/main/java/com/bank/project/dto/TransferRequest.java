package com.bank.project.dto;

import java.math.BigDecimal;

public record TransferRequest(String senderAccountNumber,
                              String receiverAccountNumber,
                              BigDecimal amount) {
}
