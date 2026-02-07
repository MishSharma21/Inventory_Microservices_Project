APC Inventory - Spring Boot CLI (MySQL)
======================================

This is a simple CLI-based Inventory Management project using:
- Spring Boot
- Spring Data JPA
- MySQL

How to run:
1. Ensure MySQL is running and create a database named `inventorydb` (see schema.sql).
2. Update `src/main/resources/application.properties` with your MySQL username/password.
3. Build & run:
   - Using Maven: `mvn spring-boot:run`
   - Or build jar: `mvn package` then `java -jar target/inventory-1.0.0.jar`

When the app starts you'll see a CLI menu to add/view/update/delete products.

Notes:
- JPA `ddl-auto=update` will create the `products` table automatically.
- If you prefer manual schema, run the provided `schema.sql`.
