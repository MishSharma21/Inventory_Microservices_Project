package com.apc.transactionservice.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    public enum Type { SALE, PURCHASE, UPDATE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;  // map directly to 'id' column in DB

    private LocalDateTime timestamp;

    @Column(name = "product_id")
    private Long productId;

    @Enumerated(EnumType.STRING)
    private Type type;

    private Integer quantity;
    private Double price;
    private String note;

    @PrePersist
    public void prePersist() {
        if (timestamp == null) timestamp = LocalDateTime.now();
    }

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
