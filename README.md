# 💳 Bank Account API

A RESTful core banking application built with Spring Boot. This project allows customers to open accounts with specific types and currencies, prevents duplicates, and exposes endpoints via Swagger (OpenAPI 3).

---

## 🚀 Features

- ✅ Create bank accounts with:
    - Currency
    - Account type
- ✅ Prevent duplicate accounts per user/type/currency
- ✅ Swagger UI for API testing
- ✅ Timestamps for created and updated records
- ✅ Clean error handling (e.g., 404 for missing customer, currency, etc.)

---

## 🔧 Technologies Used

- **Java 17+**
- **Spring Boot**
- **Spring Data JPA**
- **Spring security**
- **Hibernate**
- **MySQL / MariaDB (configurable)**
- **SpringDoc OpenAPI 3 (Swagger UI)**
- **Lombok**
- **Maven**

---

### ✅ Prerequisites
- Java 17+
- MySQL or MariadbSQL

### 🛠️ Start the app (Maven)
```bash
./mvnw spring-boot:run
