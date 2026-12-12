package com.minierp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record VoucherLineInput(
        @NotNull Long productId,
        String lotNumber,
        LocalDate expirationDate,
        @NotNull @Min(1) Integer quantity
) {}
