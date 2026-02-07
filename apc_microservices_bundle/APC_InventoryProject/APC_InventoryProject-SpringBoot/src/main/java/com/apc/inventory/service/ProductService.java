package com.apc.inventory.service;

import com.apc.inventory.model.Product;
import com.apc.inventory.model.Transaction;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    Product addProduct(Product p);
    List<Product> getAllProducts();
    Optional<Product> getProductById(Long id);
    Product updateProduct(Product p);
    boolean deleteProductById(Long id);

    /**
     * Delete a quantity from a product. If quantity equals current, delete product. If less, subtract. If more, throw exception.
     * @param id product id
     * @param quantity quantity to delete
     * @return true if deleted or updated, false if not found
     */
    boolean deleteProductQuantity(Long id, int quantity);

    // new features
    List<Product> searchByName(String name);
    List<Product> filterByCategory(String category);
    List<Product> filterByPriceRange(double min, double max);
    List<Product> sortBy(String field, boolean asc);
    List<Product> lowStockProducts();
    Transaction sellProduct(Long productId, int qty);
    Transaction purchaseProduct(Long productId, int qty);
    List<Transaction> getTransactionHistory(Long productId);
    List<Transaction> getAllTransactions();
}

