package com.bank.project.dto;

import java.math.BigDecimal;

public record DepositRequest(String receiverAccountNumber,
                             BigDecimal amount) {
}
