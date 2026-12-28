package com.facundorios.wallet.api.controller;

import com.facundorios.wallet.api.controller.dto.AccountResponse;
import com.facundorios.wallet.api.controller.dto.TransactionResponse;
import com.facundorios.wallet.api.controller.dto.TransferRequest;
import com.facundorios.wallet.api.controller.dto.TransferResponse;
import com.facundorios.wallet.api.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> TransferMoney(@RequestHeader("Idempotency-Key") UUID idempotencyKey,
                                                          @RequestBody @Valid TransferRequest request
    ) {
        UUID transactionId = accountService.executeTransfer(
                request.sourceAccountId(),
                request.destinationAccountId(),
                request.amount(),
                idempotencyKey

        );

        return ResponseEntity.ok(new TransferResponse(
                transactionId,
                request.amount(),
                "COMPLETED"));
    }
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.getAccount(accountId));
    }
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<List<TransactionResponse>> getAccountTransactions(@PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.getAccountTransactions(accountId));
    }
}
