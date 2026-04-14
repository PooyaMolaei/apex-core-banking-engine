package com.bank.project.dto;

import java.math.BigDecimal;

public record WithdrawRequest(String senderAccountNumber,
                              BigDecimal amount) {
}
