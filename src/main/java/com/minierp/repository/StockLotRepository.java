package com.minierp.repository;

import com.minierp.entity.StockLot;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockLotRepository extends JpaRepository<StockLot, Long> {
    List<StockLot> findByProductIdOrderByExpirationDateAsc(Long productId);
    Optional<StockLot> findByProductIdAndLotNumber(Long productId, String lotNumber);
}
