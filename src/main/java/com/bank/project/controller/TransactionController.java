package com.bank.project.controller;

import com.bank.project.dto.DepositRequest;
import com.bank.project.dto.TransactionResponse;
import com.bank.project.dto.TransferRequest;
import com.bank.project.dto.WithdrawRequest;
import com.bank.project.model.transaction.Transaction;
import com.bank.project.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request,
                                                        Authentication authentication) {
        log.info("Received transfer request for amount: {}", request.amount());
        Transaction tx = transactionService.transferFunds(
                authentication.getName(),
                request.senderAccountNumber(),
                request.receiverAccountNumber(),
                request.amount()
        );
        return ResponseEntity.ok(mapToResponse(tx));
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@Valid @RequestBody DepositRequest request,
                                                       Authentication authentication) {
        log.info("Received deposit request for amount: {}", request.amount());
        Transaction tx = transactionService.depositFunds(
                authentication.getName(),
                request.receiverAccountNumber(),
                request.amount()
        );
        return ResponseEntity.ok(mapToResponse(tx));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(@Valid @RequestBody WithdrawRequest request,
                                                        Authentication authentication) {
        log.info("Received withdraw request for amount: {}", request.amount());
        Transaction tx = transactionService.withdrawFunds(
                authentication.getName(),
                request.senderAccountNumber(),
                request.amount()
        );
        return ResponseEntity.ok(mapToResponse(tx));
    }

    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<Page<TransactionResponse>> getHistory(
            @PathVariable String accountNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication){
        log.info("Received history request for account: {}", accountNumber);

        Page<Transaction> transactions = transactionService.getTransactionHistory(authentication.getName(),
                accountNumber, page, size);

        Page<TransactionResponse> response =  transactions.map(this::mapToResponse);
        return ResponseEntity.ok(response);
    }

    private TransactionResponse mapToResponse(Transaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getType().name(),
                tx.getStatus().name(),
                tx.getAmount(),
                tx.getCreatedAt()
        );
    }
}
