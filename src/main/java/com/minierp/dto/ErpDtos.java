package com.minierp.dto;

import com.minierp.entity.MovementType;
import com.minierp.entity.Product;
import com.minierp.entity.StockMovement;
import com.minierp.entity.VoucherType;
import java.time.LocalDate;
import java.util.List;

public final class ErpDtos {

    private ErpDtos() {}

    public record PageInput(
            Integer page,
            Integer size
    ) {}

    public record ProductFilterInput(
            String query,
            Boolean lowStockOnly
    ) {}

    public record MovementFilterInput(
            Long productId,
            MovementType movementType,
            VoucherType voucherType,
            String voucherCode
    ) {}

    public record ProductPage(
            List<Product> content,
            int totalElements,
            int totalPages,
            int page,
            int size
    ) {}

    public record MovementPage(
            List<StockMovement> content,
            int totalElements,
            int totalPages,
            int page,
            int size
    ) {}

    public record DashboardOverview(
            long totalProducts,
            long lowStockCount,
            long totalUnitsInStock,
            long totalMovements
    ) {}

    public record CreateProductInput(
            String sku,
            String name,
            String category,
            String unit,
            Integer minStock,
            Integer initialStock
    ) {}

    public record RecordMovementInput(
            Long productId,
            MovementType movementType,
            VoucherType voucherType,
            String voucherCode,
            String lotNumber,
            LocalDate expirationDate,
            Integer quantity,
            String reason,
            String createdBy
    ) {}
}
