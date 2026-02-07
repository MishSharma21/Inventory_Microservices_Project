package com.apc.inventory;
import com.apc.inventory.model.Product;
import com.apc.inventory.model.Transaction;
import com.apc.inventory.service.ProductService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class CliRunner implements CommandLineRunner {

    private final ProductService productService;
    private final Scanner scanner = new Scanner(System.in);

    // Colors
    private final String RESET = "\u001B[0m";
    private final String RED = "\u001B[31m";
    private final String YELLOW = "\u001B[33m";
    private final String GREEN = "\u001B[32m";
    private final String CYAN = "\u001B[36m";

    public CliRunner(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public void run(String... args) {
        while (true) {
            showMenu();
            int choice = readInt();
            try {
                switch (choice) {
                    case 1 -> addProduct();
                    case 2 -> listProducts(productService.getAllProducts());
                    case 3 -> updateProduct();
                    case 4 -> deleteProduct();
                    case 5 -> searchByName();
                    case 6 -> filterByCategory();
                    case 7 -> filterByPrice();
                    case 8 -> sortProducts();
                    case 9 -> lowStockAlerts();
                    case 10 -> sellProduct();
                    case 11 -> purchaseProduct();
                    case 12 -> showTransactions();
                    case 0 -> {
                        System.out.println(GREEN + "Goodbye!" + RESET);
                        System.exit(0);
                    }
                    default -> System.out.println(RED + "Invalid choice, try again." + RESET);
                }
            } catch (Exception e) {
                System.out.println(RED + "Error: " + e.getMessage() + RESET);
            }
        }
    }

    // ================= Menu =================
    private void showMenu() {
        System.out.println("\n============================================");
        System.out.println("          STOCK & INVENTORY MANAGEMENT        ");
        System.out.println("============================================");
        System.out.println(CYAN + " 1." + RESET + " Add Product");
        System.out.println(CYAN + " 2." + RESET + " View All Products");
        System.out.println(CYAN + " 3." + RESET + " Update Product");
        System.out.println(CYAN + " 4." + RESET + " Delete Product");
        System.out.println(CYAN + " 5." + RESET + " Search by Name");
        System.out.println(CYAN + " 6." + RESET + " Filter by Category");
        System.out.println(CYAN + " 7." + RESET + " Filter by Price Range");
        System.out.println(CYAN + " 8." + RESET + " Sort Products");
        System.out.println(CYAN + " 9." + RESET + " Low Stock Alerts");
        System.out.println(CYAN + "10." + RESET + " Sell Product (Create Sale Transaction)");
        System.out.println(CYAN + "11." + RESET + " Purchase Product (Restock)");
        System.out.println(CYAN + "12." + RESET + " Transaction History");
        System.out.println(RED + " 0." + RESET + " Exit");
        System.out.println("============================================");
        System.out.print("Choose an option: ");
    }

    // ================= CRUD & Features =================
    private void addProduct() {
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();
        System.out.print("Price: ");
        double price = readDouble();
        System.out.print("Quantity: ");
        int qty = readInt();
        System.out.print("Category: ");
        String category = scanner.nextLine().trim();
        System.out.print("Brand: ");
        String brand = scanner.nextLine().trim();
        System.out.print("Low stock threshold (int): ");
        int threshold = readInt();

        Product p = new Product();
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setQuantity(qty);
        p.setCategory(category);
        p.setBrand(brand);
        p.setLowStockThreshold(threshold);

        productService.addProduct(p);
        System.out.println(GREEN + "Added product." + RESET);
    }

    private void updateProduct() {
        System.out.print("Enter product id to update: ");
        long id = readLong();
        Optional<Product> op = productService.getProductById(id);
        if (op.isEmpty()) {
            System.out.println(RED + "Product not found." + RESET);
            return;
        }
        Product p = op.get();
        System.out.printf("Current name (%s): ", p.getName());
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) p.setName(name);
        System.out.printf("Current description (%s): ", p.getDescription());
        String desc = scanner.nextLine().trim();
        if (!desc.isEmpty()) p.setDescription(desc);
        System.out.printf("Current price (%.2f): ", p.getPrice());
        String sp = scanner.nextLine().trim();
        if (!sp.isEmpty()) p.setPrice(Double.parseDouble(sp));
        System.out.printf("Current quantity (%d): ", p.getQuantity());
        String sq = scanner.nextLine().trim();
        if (!sq.isEmpty()) p.setQuantity(Integer.parseInt(sq));
        System.out.printf("Current category (%s): ", p.getCategory());
        String sc = scanner.nextLine().trim();
        if (!sc.isEmpty()) p.setCategory(sc);
        System.out.printf("Current brand (%s): ", p.getBrand());
        String sb = scanner.nextLine().trim();
        if (!sb.isEmpty()) p.setBrand(sb);
        System.out.printf("Current low stock threshold (%d): ", p.getLowStockThreshold());
        String st = scanner.nextLine().trim();
        if (!st.isEmpty()) p.setLowStockThreshold(Integer.parseInt(st));

        productService.updateProduct(p);
        System.out.println(GREEN + "Updated product." + RESET);
    }

    private void deleteProduct() {
        System.out.print("Enter product id to delete: ");
        long id = readLong();
        Optional<Product> op = productService.getProductById(id);
        if (op.isEmpty()) {
            System.out.println(RED + "Product not found." + RESET);
            return;
        }
        Product p = op.get();
        System.out.printf("Current quantity: %d\nHow much quantity do you want to delete? ", p.getQuantity());
        int qty = readInt();
        try {
            boolean ok = productService.deleteProductQuantity(id, qty);
            if (ok) {
                if (qty == p.getQuantity())
                    System.out.println(GREEN + "Product deleted." + RESET);
                else
                    System.out.println(GREEN + "Quantity updated. Remaining: " + (p.getQuantity() - qty) + RESET);
            } else {
                System.out.println(RED + "Product not found." + RESET);
            }
        } catch (Exception e) {
            System.out.println(RED + "Error: " + e.getMessage() + RESET);
        }
    }

    private void searchByName() {
        System.out.print("Enter name to search: ");
        String q = scanner.nextLine().trim();
        listProducts(productService.searchByName(q));
    }

    private void filterByCategory() {
        System.out.print("Category: ");
        String c = scanner.nextLine().trim();
        listProducts(productService.filterByCategory(c));
    }

    private void filterByPrice() {
        System.out.print("Min price: ");
        double min = readDouble();
        System.out.print("Max price: ");
        double max = readDouble();
        listProducts(productService.filterByPriceRange(min, max));
    }

    private void sortProducts() {
        System.out.print("Sort by (name/price/quantity): ");
        String field = scanner.nextLine().trim();
        System.out.print("Asc? (y/n): ");
        boolean asc = scanner.nextLine().trim().equalsIgnoreCase("y");
        listProducts(productService.sortBy(field, asc));
    }

    private void lowStockAlerts() {
        List<Product> low = productService.lowStockProducts();
        if (low.isEmpty()) {
            System.out.println(GREEN + "No low-stock products." + RESET);
        } else {
            System.out.println(RED + "Low stock products:" + RESET);
            listProducts(low);
        }
    }

    private void sellProduct() {
        System.out.print("Product id to sell: ");
        long id = readLong();
        System.out.print("Quantity to sell: ");
        int q = readInt();
        Transaction tx = productService.sellProduct(id, q);
        System.out.println(GREEN + "Sale recorded: " + tx.getQuantity() + " units of " + tx.getProduct().getName() + RESET);
    }

    private void purchaseProduct() {
        System.out.print("Product id to purchase/restock: ");
        long id = readLong();
        System.out.print("Quantity to add: ");
        int q = readInt();
        Transaction tx = productService.purchaseProduct(id, q);
        System.out.println(GREEN + "Purchase recorded: " + tx.getQuantity() + " units of " + tx.getProduct().getName() + RESET);
    }

    private void showTransactions() {
        System.out.print("Product id (or 0 for all): ");
        long id = readLong();
        List<Transaction> txs = (id == 0) ? productService.getAllTransactions() : productService.getTransactionHistory(id);
        if (txs.isEmpty()) {
            System.out.println(YELLOW + "No transactions." + RESET);
        } else {
            System.out.printf("%-5s %-8s %-8s %-20s %-30s%n", "ID", "TYPE", "QTY", "TIME", "PRODUCT");
            for (Transaction t : txs) {
                System.out.printf("%-5d %-8s %-8d %-20s %-30s%n",
                        t.getId(), t.getType(), t.getQuantity(), t.getTimestamp(),
                        t.getProduct() != null ? t.getProduct().getName() : "");
            }
        }
    }

    // ================= Helpers =================
    private void listProducts(List<Product> list) {
        if (list == null || list.isEmpty()) {
            System.out.println(YELLOW + "No products." + RESET);
            return;
        }
        System.out.printf("%-5s %-20s %-8s %-10s %-15s %-15s %-8s%n",
                "ID", "NAME", "QTY", "PRICE", "CATEGORY", "BRAND", "THRESH");
        for (Product p : list) {
            System.out.printf("%-5d %-20s %-8d %-10.2f %-15s %-15s %-8d%n",
                    p.getId(), p.getName(), p.getQuantity(), p.getPrice(),
                    p.getCategory(), p.getBrand(), p.getLowStockThreshold());
        }
    }

    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.print(RED + "Please enter a valid integer: " + RESET);
            }
        }
    }

    private long readLong() {
        while (true) {
            try {
                return Long.parseLong(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.print(RED + "Please enter a valid integer ID: " + RESET);
            }
        }
    }

    private double readDouble() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.print(RED + "Please enter a valid decimal number: " + RESET);
            }
        }
    }
}
