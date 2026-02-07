package com.apc.inventory;

import com.apc.inventory.CliRunner;
import com.apc.inventory.service.ProductService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }

    @Bean
    public CliRunner cliRunner(ProductService productService) {
        return new CliRunner(productService);
    }
}
