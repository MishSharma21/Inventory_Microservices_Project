package com.apc.inventory.repository;

import com.apc.inventory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByCategoryIgnoreCase(String category);
    List<Product> findByPriceBetween(double min, double max);

    List<Product> findAllByOrderByQuantityAsc();
    List<Product> findAllByOrderByQuantityDesc();
    List<Product> findAllByOrderByPriceAsc();
    List<Product> findAllByOrderByPriceDesc();
    List<Product> findAllByOrderByNameAsc();
    List<Product> findAllByOrderByNameDesc();

    List<Product> findByQuantityLessThan(int threshold);

    // This will be used in ProductServiceImpl for duplicate check
    Optional<Product> findByNameIgnoreCase(String name);
}
