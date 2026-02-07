package com.apc.inventory.service;

import com.apc.inventory.model.Product;
import com.apc.inventory.model.Transaction;
import com.apc.inventory.model.Transaction.Type;
import com.apc.inventory.repository.ProductRepository;
import com.apc.inventory.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final TransactionRepository txRepo;

    public ProductServiceImpl(ProductRepository productRepository, TransactionRepository txRepo) {
        this.productRepository = productRepository;
        this.txRepo = txRepo;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Product addProduct(Product p) {
        if (p.getName() == null) return productRepository.save(p);

        // Find all products with the same name (case-insensitive)
        List<Product> sameNameProducts = productRepository.findByNameContainingIgnoreCase(p.getName())
            .stream()
            .filter(prod -> prod.getName().equalsIgnoreCase(p.getName()))
            .toList();

        // Try to find a product with the same name and price
        Optional<Product> exactMatch = sameNameProducts.stream()
            .filter(prod -> {
                if (prod.getPrice() == null && p.getPrice() == null) return true;
                if (prod.getPrice() == null || p.getPrice() == null) return false;
                return prod.getPrice().equals(p.getPrice());
            })
            .findFirst();

        if (exactMatch.isPresent()) {
            Product ex = exactMatch.get();
            int existingQty = ex.getQuantity() == null ? 0 : ex.getQuantity();
            int addQty = p.getQuantity() == null ? 0 : p.getQuantity();
            ex.setQuantity(existingQty + addQty);

            if (p.getCategory() != null) ex.setCategory(p.getCategory());
            if (p.getBrand() != null) ex.setBrand(p.getBrand());
            if (p.getLowStockThreshold() != null) ex.setLowStockThreshold(p.getLowStockThreshold());
            if (p.getDescription() != null) ex.setDescription(p.getDescription());

            return productRepository.save(ex);
        }

        // No exact match, treat as new product
        if (p.getQuantity() == null) p.setQuantity(0);
        return productRepository.save(p);
    }

    @Override
    public Product updateProduct(Product p) {
        if (p.getId() == null) throw new IllegalArgumentException("Product id required for update");

        Product existing = productRepository.findById(p.getId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Merge fields instead of overwrite
        if (p.getName() != null) existing.setName(p.getName());
        if (p.getQuantity() != null) existing.setQuantity(p.getQuantity());
        if (p.getPrice() != null) existing.setPrice(p.getPrice());
        if (p.getCategory() != null) existing.setCategory(p.getCategory());
        if (p.getBrand() != null) existing.setBrand(p.getBrand());
        if (p.getLowStockThreshold() != null) existing.setLowStockThreshold(p.getLowStockThreshold());
        if (p.getDescription() != null) existing.setDescription(p.getDescription());

        return productRepository.save(existing);
    }

    @Override
    public boolean deleteProductById(Long id) {
        if (!productRepository.existsById(id)) return false;
        productRepository.deleteById(id);
        return true;
    }

    @Override
    public boolean deleteProductQuantity(Long id, int quantity) {
        Optional<Product> op = productRepository.findById(id);
        if (op.isEmpty()) return false;
        Product p = op.get();
        int current = p.getQuantity() == null ? 0 : p.getQuantity();
        if (quantity > current) throw new RuntimeException("Entered quantity exceeds available stock!");
        if (quantity == current) {
            productRepository.deleteById(id);
            return true;
        } else {
            p.setQuantity(current - quantity);
            productRepository.save(p);
            return true;
        }
    }

    @Override
    public List<Transaction> getAllTransactions() {
        return txRepo.findAllByOrderByTimestampDesc();
    }

    @Override
    public List<Transaction> getTransactionHistory(Long productId) {
    return txRepo.findByProductIdOrderByTimestampDesc(productId);
    }

    @Override
    public List<Product> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    public Transaction sellProduct(Long productId, int quantity) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        int current = p.getQuantity() == null ? 0 : p.getQuantity();
        if (quantity > current) throw new RuntimeException("Not enough stock available!");

        p.setQuantity(current - quantity);
        productRepository.save(p);

        Transaction tx = new Transaction();
        tx.setProduct(p);
        tx.setQuantity(quantity);
        tx.setType(Type.SALE);
        tx.setTimestamp(LocalDateTime.now());
        return txRepo.save(tx);
    }

    @Override
    public Transaction purchaseProduct(Long productId, int quantity) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        int current = p.getQuantity() == null ? 0 : p.getQuantity();
        p.setQuantity(current + quantity);
        productRepository.save(p);

        Transaction tx = new Transaction();
        tx.setProduct(p);
        tx.setQuantity(quantity);
        tx.setType(Type.PURCHASE);
        tx.setTimestamp(LocalDateTime.now());
        return txRepo.save(tx);
    }

    @Override
    public List<Product> filterByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }

    @Override
    public List<Product> filterByPriceRange(double min, double max) {
        return productRepository.findByPriceBetween(min, max);
    }

    @Override
    public List<Product> sortBy(String field, boolean asc) {
        return productRepository.findAll(org.springframework.data.domain.Sort.by(
                asc ? org.springframework.data.domain.Sort.Direction.ASC : org.springframework.data.domain.Sort.Direction.DESC,
                field));
    }

    @Override
    public List<Product> lowStockProducts() {
        return productRepository.findAll().stream()
                .filter(p -> {
                    int qty = p.getQuantity() == null ? 0 : p.getQuantity();
                    int threshold = p.getLowStockThreshold() == null ? 5 : p.getLowStockThreshold();
                    return qty < threshold;
                })
                .toList();
    }
}
