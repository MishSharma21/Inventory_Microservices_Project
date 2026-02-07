package com.apc.inventory.repository;

import com.apc.inventory.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Find transactions for a specific product, ordered by timestamp descending
    List<Transaction> findByProductIdOrderByTimestampDesc(Long productId);

    // Find all transactions ordered by timestamp descending
    List<Transaction> findAllByOrderByTimestampDesc();
}
