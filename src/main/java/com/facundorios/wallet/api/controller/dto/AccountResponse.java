package com.facundorios.wallet.api.controller.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        UUID userId,
        String aliasCvu,
        String currency,
        BigDecimal balance
) {}