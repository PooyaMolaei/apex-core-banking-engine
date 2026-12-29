package com.bank.project.service;

import com.bank.project.model.account.Account;
import com.bank.project.model.transaction.Transaction;
import com.bank.project.model.transaction.TransactionStatus;
import com.bank.project.model.transaction.TransactionType;
import com.bank.project.repository.account.AccountRepository;
import com.bank.project.repository.transaction.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public Transaction transferFunds (String callerUsername, String senderAccountNumber, String receiverAccountNumber, BigDecimal amount) {
        requirePositive(amount);
        log.info("Transferring Funds from {} to {}", senderAccountNumber, receiverAccountNumber);

        Account sender = accountRepository.findByAccountNumber(senderAccountNumber)
                .orElseThrow(() -> new RuntimeException("Sender account not found"));
        requireOwner(sender, callerUsername);

        Account receiver = accountRepository.findByAccountNumber(receiverAccountNumber)
                .orElseThrow(()-> new RuntimeException("Receiver account not found"));

        if(sender.getBalance().compareTo(amount) < 0) {
            log.error("Transfer failed: Insufficient funds for account {}", senderAccountNumber);
            throw new RuntimeException("Insufficient Funds");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        Transaction transaction = new Transaction();
        transaction.setFromAccount(sender);
        transaction.setToAccount(receiver);
        transaction.setAmount(amount);
        transaction.setCurrency(sender.getCurrency());
        transaction.setType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.COMPLETED);

        accountRepository.save(sender);
        accountRepository.save(receiver);
        Transaction savedTx = transactionRepository.save(transaction);

        log.info("Transfer completed successfully. Transaction ID: {}", savedTx.getId());
        return savedTx;
    }

    @Transactional
    public Transaction depositFunds (String callerUsername, String receiverAccountNumber, BigDecimal amount) {
        requirePositive(amount);
        log.info("Deposit Funds to {}", receiverAccountNumber);

        Account receiver = accountRepository.findByAccountNumber(receiverAccountNumber)
                .orElseThrow(() -> new RuntimeException("Receiver account not found"));
        requireOwner(receiver, callerUsername);

        receiver.setBalance(receiver.getBalance().add(amount));

        Transaction transaction = new Transaction();
        transaction.setToAccount(receiver);
        transaction.setAmount(amount);
        transaction.setCurrency(receiver.getCurrency());
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setStatus(TransactionStatus.COMPLETED);

        accountRepository.save(receiver);
        Transaction savedTx = transactionRepository.save(transaction);

        log.info("Deposit completed successfully. Transaction ID: {}", savedTx.getId());
        return savedTx;
    }

    @Transactional
    public Transaction withdrawFunds (String callerUsername, String senderAccountNumber, BigDecimal amount) {
        requirePositive(amount);
        log.info("Withdraw Funds from {}", senderAccountNumber);

        Account sender = accountRepository.findByAccountNumber(senderAccountNumber)
                .orElseThrow(() -> new RuntimeException("Sender account not found"));
        requireOwner(sender, callerUsername);

        if(sender.getBalance().compareTo(amount) < 0) {
            log.error("Withdraw failed: Insufficient funds for account {}", senderAccountNumber);
            throw new RuntimeException("Insufficient funds");
        }

        sender.setBalance(sender.getBalance().subtract(amount));

        Transaction transaction = new Transaction();
        transaction.setFromAccount(sender);
        transaction.setAmount(amount);
        transaction.setCurrency(sender.getCurrency());
        transaction.setType(TransactionType.WITHDRAWAL);
        transaction.setStatus(TransactionStatus.COMPLETED);

        accountRepository.save(sender);
        Transaction savedTx = transactionRepository.save(transaction);

        log.info("Withdraw completed successfully. Transaction ID: {}", savedTx.getId());
        return savedTx;
    }

    @Transactional
    public Page<Transaction> getTransactionHistory(String callerUsername,String accountNumber, int page, int size) {
        log.info("Fetching transaction history for account: {} (Page {}, Size {})", accountNumber, page, size);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        requireOwner(account, callerUsername);

        Pageable pageable = PageRequest.of(page, size);

        return transactionRepository.findTransactionHistory(accountNumber, pageable);
    }

    private void requirePositive (BigDecimal amount) {
        if (amount == null || amount.signum() <=0) {
            throw new IllegalArgumentException("Amount must be greater than zero!");
        }
    }

    private void requireOwner(Account account, String callerUsername) {
        if(!account.getUser().getUsername().equals(callerUsername)) {
            log.warn("User {} tried to use an account they do not own", callerUsername);
            throw new AccessDeniedException("You do not own this account");
        }
    }










}