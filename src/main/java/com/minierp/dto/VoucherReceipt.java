package com.minierp.dto;

import com.minierp.entity.MovementType;
import com.minierp.entity.StockMovement;
import com.minierp.entity.VoucherType;
import java.time.Instant;
import java.util.List;

public record VoucherReceipt(
        String voucherCode,
        VoucherType voucherType,
        MovementType movementType,
        Instant createdAt,
        List<StockMovement> movements
) {}
