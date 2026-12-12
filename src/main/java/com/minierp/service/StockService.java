package com.minierp.service;

import com.minierp.dto.ErpDtos.CreateProductInput;
import com.minierp.dto.ErpDtos.DashboardOverview;
import com.minierp.dto.ErpDtos.MovementFilterInput;
import com.minierp.dto.ErpDtos.MovementPage;
import com.minierp.dto.ErpDtos.PageInput;
import com.minierp.dto.ErpDtos.ProductFilterInput;
import com.minierp.dto.ErpDtos.ProductPage;
import com.minierp.dto.ErpDtos.RecordMovementInput;
import com.minierp.dto.RecordMultiLineVoucherInput;
import com.minierp.dto.VoucherLineInput;
import com.minierp.dto.VoucherReceipt;
import com.minierp.entity.MovementType;
import com.minierp.entity.Product;
import com.minierp.entity.StockLot;
import com.minierp.entity.StockMovement;
import com.minierp.entity.VoucherType;
import com.minierp.exception.InsufficientStockException;
import com.minierp.repository.ProductRepository;
import com.minierp.repository.StockLotRepository;
import com.minierp.repository.StockMovementRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;
    private final StockLotRepository lotRepository;

    public StockService(
            ProductRepository productRepository,
            StockMovementRepository movementRepository,
            StockLotRepository lotRepository
    ) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        this.lotRepository = lotRepository;
    }

    @Transactional(readOnly = true)
    public DashboardOverview getDashboardOverview() {
        List<Product> allProducts = productRepository.findAll();
        long totalProducts = allProducts.size();
        long lowStockCount = allProducts.stream().filter(Product::isLowStock).count();
        long totalUnitsInStock = allProducts.stream()
                .mapToLong(p -> p.getCurrentQuantity() != null ? p.getCurrentQuantity() : 0L)
                .sum();
        long totalMovements = movementRepository.count();
        return new DashboardOverview(
                totalProducts,
                lowStockCount,
                totalUnitsInStock,
                totalMovements
        );
    }

    @Transactional(readOnly = true)
    public ProductPage searchProducts(ProductFilterInput filter, PageInput pageInput) {
        int page = (pageInput != null && pageInput.page() != null && pageInput.page() >= 0)
                ? pageInput.page() : 0;
        int size = (pageInput != null && pageInput.size() != null && pageInput.size() > 0)
                ? pageInput.size() : 10;

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<Product> result = productRepository.findAll(pageable);

        String q = (filter != null && filter.query() != null)
                ? filter.query().trim().toLowerCase() : "";
        boolean lowStockOnly = filter != null && Boolean.TRUE.equals(filter.lowStockOnly());

        List<Product> filtered = result.getContent().stream()
                .filter(p -> q.isEmpty()
                        || (p.getName() != null && p.getName().toLowerCase().contains(q))
                        || (p.getSku() != null && p.getSku().toLowerCase().contains(q))
                        || (p.getCategory() != null && p.getCategory().toLowerCase().contains(q)))
                .filter(p -> !lowStockOnly || p.isLowStock())
                .toList();

        return new ProductPage(
                filtered,
                (int) result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    @Transactional(readOnly = true)
    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produit introuvable : id=" + id));
    }

    @Transactional(readOnly = true)
    public MovementPage searchMovements(MovementFilterInput filter, PageInput pageInput) {
        int page = (pageInput != null && pageInput.page() != null && pageInput.page() >= 0)
                ? pageInput.page() : 0;
        int size = (pageInput != null && pageInput.size() != null && pageInput.size() > 0)
                ? pageInput.size() : 15;

        List<StockMovement> allSorted = movementRepository.findAll(
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        String codeQuery = (filter != null && filter.voucherCode() != null && !filter.voucherCode().isBlank())
                ? filter.voucherCode().trim().toLowerCase()
                : null;

        List<StockMovement> filtered = allSorted.stream()
                .filter(m -> filter == null || filter.productId() == null
                        || (m.getProduct() != null && filter.productId().equals(m.getProduct().getId())))
                .filter(m -> filter == null || filter.movementType() == null
                        || filter.movementType() == m.getMovementType())
                .filter(m -> filter == null || filter.voucherType() == null
                        || filter.voucherType() == m.getVoucherType())
                .filter(m -> codeQuery == null
                        || (m.getVoucherCode() != null
                        && m.getVoucherCode().toLowerCase().contains(codeQuery)))
                .toList();

        int totalElements = filtered.size();
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        int fromIndex = Math.min(page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<StockMovement> pageContent = filtered.subList(fromIndex, toIndex);

        return new MovementPage(
                pageContent,
                totalElements,
                totalPages,
                page,
                size
        );
    }

    @Transactional(readOnly = true)
    public List<StockLot> getLotsByProduct(Long productId) {
        return lotRepository.findByProductIdOrderByExpirationDateAsc(productId);
    }

    @Transactional
    public Product createProduct(CreateProductInput input) {
        if (input == null || input.name() == null || input.name().isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire.");
        }
        int initialStock = input.initialStock() != null ? Math.max(0, input.initialStock()) : 0;
        int minStock = input.minStock() != null ? Math.max(0, input.minStock()) : 10;

        Product product = new Product();
        product.setSku(input.sku() != null ? input.sku().trim().toUpperCase() : null);
        product.setName(input.name().trim());
        product.setCategory(input.category() != null ? input.category().trim() : "Général");
        product.setWarehouseZone(input.unit() != null ? input.unit().trim() : "ZONE-A");
        product.setMinThreshold(minStock);
        product.setCurrentQuantity(initialStock);

        return productRepository.save(product);
    }

    @Transactional
    public StockMovement recordMovement(RecordMovementInput input) {
        if (input == null || input.productId() == null) {
            throw new IllegalArgumentException("L'identifiant du produit est obligatoire.");
        }
        if (input.quantity() == null || input.quantity() <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }
        if (input.movementType() == null || input.voucherType() == null) {
            throw new IllegalArgumentException("Le type de mouvement et le type de bon sont obligatoires.");
        }

        Product product = getProduct(input.productId());
        int currentQty = product.getCurrentQuantity() != null ? product.getCurrentQuantity() : 0;
        int qty = input.quantity();

        int delta = switch (input.movementType()) {
            case IN, RETURN -> qty;
            case OUT -> -qty;
            case ADJUSTMENT -> qty;
        };

        int nextQty = currentQty + delta;
        if (nextQty < 0) {
            throw new InsufficientStockException(
                    "Stock insuffisant pour " + product.getName()
                            + " (disponible : " + currentQty + ", demandé : " + qty + ")."
            );
        }

        String normalizedLot = (input.lotNumber() != null && !input.lotNumber().isBlank())
                ? input.lotNumber().trim().toUpperCase()
                : null;
        LocalDate expDate = input.expirationDate();

        if (normalizedLot != null) {
            StockLot lot = lotRepository
                    .findByProductIdAndLotNumber(product.getId(), normalizedLot)
                    .orElseGet(() -> {
                        StockLot newLot = new StockLot();
                        newLot.setProduct(product);
                        newLot.setLotNumber(normalizedLot);
                        newLot.setQuantity(0);
                        return newLot;
                    });

            if (input.movementType() == MovementType.OUT
                    && lot.getExpirationDate() != null
                    && lot.getExpirationDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Le lot " + normalizedLot + " est périmé depuis le " + lot.getExpirationDate() + "."
                );
            }

            if (expDate != null) {
                lot.setExpirationDate(expDate);
            }
            int nextLotQty = (lot.getQuantity() != null ? lot.getQuantity() : 0) + delta;
            if (nextLotQty < 0) {
                throw new InsufficientStockException(
                        "Quantité insuffisante sur le lot " + normalizedLot
                                + " pour " + product.getName() + "."
                );
            }
            lot.setQuantity(nextLotQty);
            lotRepository.save(lot);
        }

        product.setCurrentQuantity(nextQty);
        productRepository.save(product);

        String voucherCode = (input.voucherCode() != null && !input.voucherCode().isBlank())
                ? input.voucherCode().trim().toUpperCase()
                : null;
        String createdBy = (input.createdBy() != null && !input.createdBy().isBlank())
                ? input.createdBy().trim()
                : "MAGASINIER-1";

        StockMovement movement = new StockMovement(
                product,
                input.movementType(),
                input.voucherType(),
                voucherCode,
                normalizedLot,
                delta,
                currentQty,
                nextQty,
                input.reason(),
                createdBy
        );

        return movementRepository.save(movement);
    }

    @Transactional
    public List<StockMovement> recordFefoOutMovement(
            Long productId,
            int quantityToOut,
            VoucherType voucherType,
            String voucherCode,
            String reason,
            String createdBy
    ) {
        if (productId == null) {
            throw new IllegalArgumentException("L'identifiant du produit est obligatoire.");
        }
        if (quantityToOut <= 0) {
            throw new IllegalArgumentException("La quantité de sortie doit être supérieure à zéro.");
        }
        if (voucherType == null) {
            throw new IllegalArgumentException("Le type de bon (voucherType) est obligatoire.");
        }

        Product product = getProduct(productId);
        int currentQty = product.getCurrentQuantity() != null ? product.getCurrentQuantity() : 0;
        if (currentQty < quantityToOut) {
            throw new InsufficientStockException(
                    "Stock global insuffisant pour " + product.getName()
                            + " (disponible : " + currentQty + ", demandé : " + quantityToOut + ")."
            );
        }

        LocalDate today = LocalDate.now();
        List<StockLot> eligibleLots = lotRepository
                .findByProductIdOrderByExpirationDateAsc(productId)
                .stream()
                .filter(lot -> lot.getQuantity() != null && lot.getQuantity() > 0)
                .filter(lot -> lot.getExpirationDate() == null || !lot.getExpirationDate().isBefore(today))
                .toList();

        int remainingToDeduct = quantityToOut;
        int runningProductQty = currentQty;
        String normalizedVoucherCode = (voucherCode != null && !voucherCode.isBlank())
                ? voucherCode.trim().toUpperCase()
                : null;
        String actor = (createdBy != null && !createdBy.isBlank())
                ? createdBy.trim()
                : "MAGASINIER-1";

        List<StockMovement> movements = new ArrayList<>();

        for (StockLot lot : eligibleLots) {
            if (remainingToDeduct == 0) {
                break;
            }

            int lotAvailable = lot.getQuantity();
            int take = Math.min(lotAvailable, remainingToDeduct);

            lot.setQuantity(lotAvailable - take);
            lotRepository.save(lot);

            int before = runningProductQty;
            int after = before - take;
            runningProductQty = after;

            StockMovement mv = new StockMovement(
                    product,
                    MovementType.OUT,
                    voucherType,
                    normalizedVoucherCode,
                    lot.getLotNumber(),
                    -take,
                    before,
                    after,
                    reason,
                    actor
            );
            movements.add(movementRepository.save(mv));
            remainingToDeduct -= take;
        }

        if (remainingToDeduct > 0) {
            throw new IllegalStateException(
                    "Impossible de couvrir " + quantityToOut + " unité(s) avec des lots valides (non périmés) pour "
                            + product.getName() + ". Vérifiez les lots ou utilisez un mouvement direct."
            );
        }

        product.setCurrentQuantity(runningProductQty);
        productRepository.save(product);

        return movements;
    }

    @Transactional
    public VoucherReceipt recordMultiLineVoucher(RecordMultiLineVoucherInput input) {
        if (input == null) {
            throw new IllegalArgumentException("Les données du bon sont obligatoires.");
        }
        if (input.voucherCode() == null || input.voucherCode().isBlank()) {
            throw new IllegalArgumentException("Le code du bon est obligatoire.");
        }
        if (input.lines() == null || input.lines().isEmpty()) {
            throw new IllegalArgumentException(
                    "Un bon multi-lignes doit contenir au moins une ligne."
            );
        }

        String voucherCode = input.voucherCode().trim().toUpperCase();
        String createdBy = (input.createdBy() == null || input.createdBy().isBlank())
                ? "MAGASINIER-1"
                : input.createdBy().trim();

        List<StockMovement> createdMovements = new ArrayList<>();

        for (VoucherLineInput line : input.lines()) {
            RecordMovementInput singleInput = new RecordMovementInput(
                    line.productId(),
                    input.movementType(),
                    input.voucherType(),
                    voucherCode,
                    (line.lotNumber() != null && !line.lotNumber().isBlank())
                            ? line.lotNumber().trim().toUpperCase()
                            : null,
                    line.expirationDate(),
                    line.quantity(),
                    input.reason(),
                    createdBy
            );

            createdMovements.add(this.recordMovement(singleInput));
        }

        Instant timestamp = createdMovements.isEmpty()
                ? Instant.now()
                : createdMovements.get(0).getCreatedAt();

        return new VoucherReceipt(
                voucherCode,
                input.voucherType(),
                input.movementType(),
                timestamp,
                createdMovements
        );
    }
}
