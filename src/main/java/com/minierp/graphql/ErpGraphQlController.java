package com.minierp.graphql;

import com.minierp.dto.ErpDtos.CreateProductInput;
import com.minierp.dto.ErpDtos.DashboardOverview;
import com.minierp.dto.ErpDtos.MovementFilterInput;
import com.minierp.dto.ErpDtos.MovementPage;
import com.minierp.dto.ErpDtos.PageInput;
import com.minierp.dto.ErpDtos.ProductFilterInput;
import com.minierp.dto.ErpDtos.ProductPage;
import com.minierp.dto.ErpDtos.RecordMovementInput;
import com.minierp.dto.RecordMultiLineVoucherInput;
import com.minierp.dto.VoucherReceipt;
import com.minierp.entity.Product;
import com.minierp.entity.StockLot;
import com.minierp.entity.StockMovement;
import com.minierp.service.StockService;
import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class ErpGraphQlController {

    private final StockService stockService;

    public ErpGraphQlController(StockService stockService) {
        this.stockService = stockService;
    }

    @QueryMapping
    public DashboardOverview dashboardOverview() {
        return stockService.getDashboardOverview();
    }

    @QueryMapping
    public ProductPage products(
            @Argument ProductFilterInput filter,
            @Argument PageInput page
    ) {
        return stockService.searchProducts(filter, page);
    }

    @QueryMapping
    public ProductPage searchProducts(
            @Argument ProductFilterInput filter,
            @Argument PageInput page
    ) {
        return stockService.searchProducts(filter, page);
    }

    @QueryMapping
    public Product product(@Argument Long id) {
        return stockService.getProduct(id);
    }

    @QueryMapping
    public MovementPage movements(
            @Argument MovementFilterInput filter,
            @Argument PageInput page
    ) {
        return stockService.searchMovements(filter, page);
    }

    @QueryMapping
    public List<StockLot> lotsByProduct(@Argument Long productId) {
        return stockService.getLotsByProduct(productId);
    }

    @MutationMapping
    public Product createProduct(@Argument CreateProductInput input) {
        return stockService.createProduct(input);
    }

    @MutationMapping
    public StockMovement recordMovement(@Argument RecordMovementInput input) {
        return stockService.recordMovement(input);
    }

    @MutationMapping
    public VoucherReceipt recordMultiLineVoucher(
            @Argument RecordMultiLineVoucherInput input
    ) {
        return stockService.recordMultiLineVoucher(input);
    }
}
