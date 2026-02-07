APC Inventory Microservices (Product + Transaction)
--------------------------------------------------
What I added:
- product-service (Spring Boot 3.2.6, Java 17) running on port 8081
- transaction-service (Spring Boot 3.2.6, Java 17) running on port 8082
- minimal static frontend (products.html, transactions.html) to view data from both services.

Important:
- Both services use MySQL. Update src/main/resources/application.properties in each service with your DB credentials.
  Example:
    spring.datasource.url=jdbc:mysql://localhost:3306/apc_inventory?useSSL=false&serverTimezone=UTC
    spring.datasource.username=root
    spring.datasource.password=yourpassword
- Create two separate schemas or reuse the same schema (the entities have table names `products` and `transactions`).
- To run:
    cd microservices_out/product-service
    mvn spring-boot:run
  and in another terminal:
    cd microservices_out/transaction-service
    mvn spring-boot:run
- Frontend is static and expects product-service at http://localhost:8081 and transaction-service at http://localhost:8082

Notes:
- I generated compact, ready-to-run microservice projects by extracting models and controllers from your APC monolith and
  adapting them to standalone microservices. You may need to adjust package names or DB credentials.
- If you want Dockerfiles or Kubernetes manifests, tell me and I'll add them.
