package com.minierp.dto;

import com.minierp.entity.MovementType;
import com.minierp.entity.VoucherType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record RecordMultiLineVoucherInput(
        @NotNull MovementType movementType,
        @NotNull VoucherType voucherType,
        @NotBlank String voucherCode,
        String reason,
        String createdBy,
        @NotEmpty @Valid List<VoucherLineInput> lines
) {}
