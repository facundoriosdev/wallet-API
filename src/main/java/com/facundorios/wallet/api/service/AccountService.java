package com.facundorios.wallet.api.service;

import com.facundorios.wallet.api.controller.dto.AccountResponse;
import com.facundorios.wallet.api.controller.dto.TransactionResponse;
import com.facundorios.wallet.api.domain.Account;
import com.facundorios.wallet.api.domain.Transaction;
import com.facundorios.wallet.api.repository.AccountRepository;
import com.facundorios.wallet.api.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public UUID executeTransfer(UUID sourceAccountId,
                                UUID destinationAccountId,
                                BigDecimal amount,
                                UUID idempotencyKey) {
        if (sourceAccountId == null || destinationAccountId == null || amount == null || idempotencyKey == null) {
            throw new IllegalArgumentException("Source account, destination account, amount, and idempotency key are required");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0 || amount.scale() > 4) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero with at most 4 decimal places");
        }
        if (sourceAccountId.equals(destinationAccountId)) {
            throw new IllegalArgumentException("Transfer source account and destination account must not be the same");
        }

        // 1. Chequeo de idempotencia: si ya se procesó esta clave, devolvemos esa misma transacción sin tocar saldos
        Optional<Transaction> existingTransaction = transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existingTransaction.isPresent()) {
            return existingTransaction.get().getId();
        }

        // 2. Lógica de transferencia normal
        Account sourceAccount = accountRepository.findById(sourceAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Source account not found"));
        Account destinationAccount = accountRepository.findById(destinationAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Destination account not found"));

        if (!sourceAccount.getCurrency().equals(destinationAccount.getCurrency())) {
            throw new IllegalArgumentException("Source and destination accounts must have the same currency");
        }
        if (sourceAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        String destAlias = destinationAccount.getAliasCvu();
        if (destAlias == null || destAlias.isBlank()) {
            throw new IllegalArgumentException("Destination account does not have a valid alias");
        }

        sourceAccount.setBalance(sourceAccount.getBalance().subtract(amount));
        destinationAccount.setBalance(destinationAccount.getBalance().add(amount));

        Transaction transaction = new Transaction(
                sourceAccountId,
                destinationAccountId,
                amount,
                "TRANSFER",
                "COMPLETED",
                idempotencyKey
        );

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);
        transactionRepository.save(transaction);

        return transaction.getId();
    }
    @Transactional(readOnly = true)
    public AccountResponse getAccount(UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        return new AccountResponse(
                account.getId(),
                account.getUserId(),
                account.getAliasCvu(),
                account.getCurrency(),
                account.getBalance()
        );
    }
    @Transactional(readOnly = true)
    public List<TransactionResponse> getAccountTransactions(UUID accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new IllegalArgumentException("Account not found");
        }

        return transactionRepository
                .findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(accountId, accountId)
                .stream()
                .map(tx -> new TransactionResponse(
                        tx.getId(),
                        tx.getSourceAccountId(),
                        tx.getDestinationAccountId(),
                        tx.getAmount(),
                        tx.getType(),
                        tx.getStatus(),
                        tx.getCreatedAt()
                ))
                .toList();
    }
}