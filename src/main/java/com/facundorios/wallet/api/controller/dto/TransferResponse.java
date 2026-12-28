package com.facundorios.wallet.api.controller.dto;
import java.math.BigDecimal;
import java.util.UUID;
public record TransferResponse(UUID transactionId,
                               BigDecimal amount,
                               String status
) {}
