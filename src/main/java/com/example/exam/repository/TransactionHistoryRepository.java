package com.example.exam.repository;

import com.example.exam.entity.TransactionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, Long> {

    /**
     * Câu 3.1 — Method Query: tất cả biên lai của một ví, có phân trang.
     */
    Page<TransactionHistory> findByWallet_Id(Long walletId, Pageable pageable);

    /**
     * Câu 3.2 — Custom Query (HQL): biên lai có số tiền lớn hơn ngưỡng truyền vào.
     */
    @Query("SELECT t FROM TransactionHistory t WHERE t.amount > :minAmount")
    List<TransactionHistory> findByAmountGreaterThan(@Param("minAmount") BigDecimal minAmount);
}
