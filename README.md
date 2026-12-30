# Product Management & Order Processing System

A complete, production-ready REST API backend built with Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA, Hibernate, and MySQL 8.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Technologies Used](#technologies-used)
3. [Folder Structure](#folder-structure)
4. [MySQL Database Setup](#mysql-database-setup)
5. [Application Setup & Execution](#application-setup--execution)
6. [Default Credentials](#default-credentials)
7. [Role Permissions](#role-permissions)
8. [API Endpoints](#api-endpoints)
9. [Sample JSON Requests & Responses](#sample-json-requests--responses)
10. [Postman Testing Instructions](#postman-testing-instructions)
11. [GitHub Upload Instructions](#github-upload-instructions)

---

## Project Overview

This system provides a fully secured, role-based backend for managing products, categories, inventory, shopping carts, delivery addresses, and orders.

**Three roles are supported:**

| Role        | Capabilities |
|-------------|-------------|
| USER        | Browse products, manage cart, manage addresses, place and view own orders |
| ADMIN       | All USER permissions + manage products and inventory |
| SUPER_ADMIN | All ADMIN permissions + manage users, roles, categories, and view all orders |

**Key design decisions:**
- JWT stateless authentication — no server-side sessions.
- Order totals are always calculated on the backend; client-supplied totals are ignored.
- Inventory is decremented only after all validations pass, inside a single `@Transactional` method with pessimistic write locks to prevent overselling.
- Passwords are never stored in plain text or returned in any API response.
- Cart is cleared only after a successful order placement.

---

## Technologies Used

| Technology          | Version  | Purpose                          |
|---------------------|----------|----------------------------------|
| Java                | 17       | Language                         |
| Spring Boot         | 3.2.0    | Framework                        |
| Spring Security     | 6.x      | Authentication & Authorization   |
| Spring Data JPA     | 3.x      | Data access layer                |
| Hibernate           | 6.x      | ORM                              |
| MySQL               | 8.x      | Relational database              |
| jjwt                | 0.11.5   | JWT generation & validation      |
| Lombok              | Latest   | Boilerplate reduction            |
| Maven               | 3.x      | Build tool                       |

---

## Folder Structure

```
ProductOrder/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/productorder/app/
    │   │   ├── ProductOrderApplication.java        ← Main class
    │   │   ├── config/
    │   │   │   ├── DataInitializer.java            ← Seeds roles + super admin
    │   │   │   ├── MapperUtil.java                 ← Entity → DTO conversion
    │   │   │   └── SecurityConfig.java             ← Spring Security config
    │   │   ├── controller/
    │   │   │   ├── AuthController.java
    │   │   │   ├── ProductController.java
    │   │   │   ├── AdminProductController.java
    │   │   │   ├── CategoryController.java
    │   │   │   ├── SuperAdminCategoryController.java
    │   │   │   ├── CartController.java
    │   │   │   ├── AddressController.java
    │   │   │   ├── OrderController.java
    │   │   │   ├── AdminInventoryController.java
    │   │   │   └── SuperAdminController.java
    │   │   ├── dto/
    │   │   │   ├── request/
    │   │   │   │   ├── RegisterRequest.java
    │   │   │   │   ├── LoginRequest.java
    │   │   │   │   ├── ProductRequest.java
    │   │   │   │   ├── ProductUpdateRequest.java
    │   │   │   │   ├── ProductStatusRequest.java
    │   │   │   │   ├── CategoryRequest.java
    │   │   │   │   ├── CartItemRequest.java
    │   │   │   │   ├── CartItemUpdateRequest.java
    │   │   │   │   ├── AddressRequest.java
    │   │   │   │   ├── CheckoutRequest.java
    │   │   │   │   ├── InventoryUpdateRequest.java
    │   │   │   │   └── UpdateRoleRequest.java
    │   │   │   └── response/
    │   │   │       ├── ApiResponse.java
    │   │   │       ├── AuthResponse.java
    │   │   │       ├── UserResponse.java
    │   │   │       ├── CategoryResponse.java
    │   │   │       ├── ProductResponse.java
    │   │   │       ├── InventoryResponse.java
    │   │   │       ├── CartItemResponse.java
    │   │   │       ├── CartResponse.java
    │   │   │       ├── AddressResponse.java
    │   │   │       ├── OrderItemResponse.java
    │   │   │       └── OrderResponse.java
    │   │   ├── entity/
    │   │   │   ├── Role.java
    │   │   │   ├── User.java
    │   │   │   ├── Category.java
    │   │   │   ├── Product.java
    │   │   │   ├── Inventory.java
    │   │   │   ├── Address.java
    │   │   │   ├── Cart.java
    │   │   │   ├── CartItem.java
    │   │   │   ├── Order.java
    │   │   │   └── OrderItem.java
    │   │   ├── exception/
    │   │   │   ├── BadRequestException.java
    │   │   │   ├── DuplicateResourceException.java
    │   │   │   ├── EmptyCartException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── InsufficientStockException.java
    │   │   │   ├── ProductDisabledException.java
    │   │   │   ├── ResourceNotFoundException.java
    │   │   │   └── UnauthorizedAccessException.java
    │   │   ├── repository/
    │   │   │   ├── RoleRepository.java
    │   │   │   ├── UserRepository.java
    │   │   │   ├── CategoryRepository.java
    │   │   │   ├── ProductRepository.java
    │   │   │   ├── InventoryRepository.java
    │   │   │   ├── CartRepository.java
    │   │   │   ├── CartItemRepository.java
    │   │   │   ├── AddressRepository.java
    │   │   │   └── OrderRepository.java
    │   │   ├── security/
    │   │   │   ├── JwtUtils.java
    │   │   │   ├── UserDetailsImpl.java
    │   │   │   ├── UserDetailsServiceImpl.java
    │   │   │   ├── JwtAuthenticationFilter.java
    │   │   │   └── JwtAuthEntryPoint.java
    │   │   └── service/
    │   │       ├── AuthService.java
    │   │       ├── ProductService.java
    │   │       ├── CategoryService.java
    │   │       ├── CartService.java
    │   │       ├── AddressService.java
    │   │       ├── OrderService.java
    │   │       ├── InventoryService.java
    │   │       ├── UserManagementService.java
    │   │       └── impl/
    │   │           ├── AuthServiceImpl.java
    │   │           ├── ProductServiceImpl.java
    │   │           ├── CategoryServiceImpl.java
    │   │           ├── CartServiceImpl.java
    │   │           ├── AddressServiceImpl.java
    │   │           ├── OrderServiceImpl.java
    │   │           ├── InventoryServiceImpl.java
    │   │           └── UserManagementServiceImpl.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/productorder/app/
            └── ProductOrderApplicationTests.java
```

---

## MySQL Database Setup

### Step 1 — Install MySQL 8

Download from https://dev.mysql.com/downloads/mysql/ and install if not already present.

### Step 2 — Create the database

Open MySQL Workbench or the MySQL CLI and run:

```sql
CREATE DATABASE product_order_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Step 3 — Create a dedicated user (recommended)

```sql
CREATE USER 'appuser'@'localhost' IDENTIFIED BY 'StrongPassword@123';
GRANT ALL PRIVILEGES ON product_order_db.* TO 'appuser'@'localhost';
FLUSH PRIVILEGES;
```

### Step 4 — Update application.properties

Open `src/main/resources/application.properties` and set:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/product_order_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=appuser
spring.datasource.password=StrongPassword@123
```

> Hibernate will auto-create all tables on first run because `spring.jpa.hibernate.ddl-auto=update`.  
> No manual SQL schema script is needed.

---

## Application Setup & Execution

### Prerequisites

- Java 17 (verify: `java -version`)
- Maven 3.6+ (verify: `mvn -version`)
- MySQL 8 running locally

### Steps

```bash
# 1. Navigate to the project root
cd ProductOrder

# 2. Build the project
mvn clean install -DskipTests

# 3. Run the application
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

On first startup the `DataInitializer` automatically creates all roles and the default SUPER_ADMIN account. Watch the console for the confirmation log message.

---

## Default Credentials

| Role        | Email                          | Password        |
|-------------|-------------------------------|-----------------|
| SUPER_ADMIN | superadmin@productorder.com   | SuperAdmin@123  |

> **Change this password before any public or production deployment.**

To promote a registered user to ADMIN or SUPER_ADMIN, use:  
`PUT /api/super-admin/users/{id}/role` with body `{ "roleName": "ADMIN" }`

---

## Role Permissions

| Endpoint Group              | USER | ADMIN | SUPER_ADMIN |
|-----------------------------|:----:|:-----:|:-----------:|
| POST /api/auth/**           | ✓    | ✓     | ✓           |
| GET  /api/products/**       | ✓    | ✓     | ✓           |
| GET  /api/categories        | ✓    | ✓     | ✓           |
| /api/cart/**                | ✓    |       |             |
| /api/addresses/**           | ✓    | ✓     | ✓           |
| POST /api/orders/checkout   | ✓    |       |             |
| GET  /api/orders/my-orders  | ✓    |       |             |
| GET  /api/orders/{id}       | ✓    | ✓     | ✓           |
| /api/admin/products/**      |      | ✓     | ✓           |
| /api/admin/inventory/**     |      | ✓     | ✓           |
| /api/super-admin/categories |      |       | ✓           |
| /api/super-admin/users/**   |      |       | ✓           |
| GET /api/super-admin/orders |      |       | ✓           |

---

## API Endpoints

### Authentication

| Method | Endpoint              | Access | Description              |
|--------|-----------------------|--------|--------------------------|
| POST   | /api/auth/register    | Public | Register a new user      |
| POST   | /api/auth/login       | Public | Login and get JWT token  |

### Products

| Method | Endpoint                              | Access           | Description                     |
|--------|---------------------------------------|------------------|---------------------------------|
| GET    | /api/products                         | Public           | List all active products        |
| GET    | /api/products/{id}                    | Public           | Get product by ID               |
| GET    | /api/products/category/{categoryId}   | Public           | Products by category            |
| POST   | /api/admin/products                   | ADMIN, SUPER_ADMIN | Create product + initial stock |
| PUT    | /api/admin/products/{id}              | ADMIN, SUPER_ADMIN | Update product details         |
| PATCH  | /api/admin/products/{id}/status       | ADMIN, SUPER_ADMIN | Enable / disable product       |

### Categories

| Method | Endpoint                           | Access      | Description          |
|--------|------------------------------------|-------------|----------------------|
| GET    | /api/categories                    | Public      | List all categories  |
| POST   | /api/super-admin/categories        | SUPER_ADMIN | Create category      |
| PUT    | /api/super-admin/categories/{id}   | SUPER_ADMIN | Update category      |
| DELETE | /api/super-admin/categories/{id}   | SUPER_ADMIN | Delete category      |

### Cart

| Method | Endpoint                   | Access | Description               |
|--------|----------------------------|--------|---------------------------|
| GET    | /api/cart                  | USER   | View cart                 |
| POST   | /api/cart/items            | USER   | Add item to cart          |
| PUT    | /api/cart/items/{itemId}   | USER   | Update item quantity      |
| DELETE | /api/cart/items/{itemId}   | USER   | Remove item from cart     |

### Addresses

| Method | Endpoint         | Access              | Description              |
|--------|------------------|---------------------|--------------------------|
| POST   | /api/addresses   | Authenticated       | Save a delivery address  |
| GET    | /api/addresses   | Authenticated       | List own addresses       |

### Orders

| Method | Endpoint                     | Access      | Description                  |
|--------|------------------------------|-------------|------------------------------|
| POST   | /api/orders/checkout         | USER        | Place order from cart        |
| GET    | /api/orders/my-orders        | USER        | View own orders              |
| GET    | /api/orders/{id}             | Authenticated | View a single order        |
| GET    | /api/super-admin/orders      | SUPER_ADMIN | View all orders              |

### Inventory

| Method | Endpoint                           | Access           | Description             |
|--------|------------------------------------|------------------|-------------------------|
| GET    | /api/admin/inventory               | ADMIN, SUPER_ADMIN | View all stock levels |
| PUT    | /api/admin/inventory/{productId}   | ADMIN, SUPER_ADMIN | Update stock quantity  |

### User Management

| Method | Endpoint                           | Access      | Description           |
|--------|------------------------------------|-------------|-----------------------|
| GET    | /api/super-admin/users             | SUPER_ADMIN | List all users        |
| PUT    | /api/super-admin/users/{id}/role   | SUPER_ADMIN | Update a user's role  |

---

## Sample JSON Requests & Responses

### Register

**POST /api/auth/register**
```json
{
  "fullName": "Jane Doe",
  "email": "jane@example.com",
  "password": "Secret@123",
  "phone": "9876543210"
}
```
Response `201 Created`:
```json
{
  "success": true,
  "message": "User registered successfully.",
  "data": {
    "id": 2,
    "fullName": "Jane Doe",
    "email": "jane@example.com",
    "phone": "9876543210",
    "enabled": true,
    "roles": ["ROLE_USER"],
    "createdAt": "2026-12-30T10:00:00"
  }
}
```

### Login

**POST /api/auth/login**
```json
{
  "email": "jane@example.com",
  "password": "Secret@123"
}
```
Response `200 OK`:
```json
{
  "success": true,
  "message": "Login successful.",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "userId": 2,
    "email": "jane@example.com",
    "fullName": "Jane Doe",
    "roles": ["ROLE_USER"]
  }
}
```

### Create Category (SUPER_ADMIN)

**POST /api/super-admin/categories**
```json
{
  "name": "Electronics",
  "description": "Electronic gadgets and accessories"
}
```
Response `201 Created`:
```json
{
  "success": true,
  "message": "Category created.",
  "data": {
    "id": 1,
    "name": "Electronics",
    "description": "Electronic gadgets and accessories",
    "createdAt": "2026-12-30T10:05:00"
  }
}
```

### Create Product (ADMIN)

**POST /api/admin/products**
```json
{
  "name": "Wireless Headphones",
  "description": "Noise-cancelling over-ear headphones",
  "price": 2999.99,
  "categoryId": 1,
  "stockQuantity": 50
}
```
Response `201 Created`:
```json
{
  "success": true,
  "message": "Product created.",
  "data": {
    "id": 1,
    "name": "Wireless Headphones",
    "description": "Noise-cancelling over-ear headphones",
    "price": 2999.99,
    "enabled": true,
    "categoryId": 1,
    "categoryName": "Electronics",
    "stockQuantity": 50,
    "createdAt": "2026-12-30T10:10:00",
    "updatedAt": "2026-12-30T10:10:00"
  }
}
```

### Add Item to Cart (USER)

**POST /api/cart/items**
```json
{
  "productId": 1,
  "quantity": 2
}
```
Response `200 OK`:
```json
{
  "success": true,
  "message": "Item added to cart.",
  "data": {
    "cartId": 1,
    "items": [
      {
        "id": 1,
        "productId": 1,
        "productName": "Wireless Headphones",
        "unitPrice": 2999.99,
        "quantity": 2,
        "subtotal": 5999.98
      }
    ],
    "cartTotal": 5999.98
  }
}
```

### Add Address (USER)

**POST /api/addresses**
```json
{
  "fullName": "Jane Doe",
  "phone": "9876543210",
  "addressLine1": "123 MG Road",
  "addressLine2": "Apt 4B",
  "city": "Bangalore",
  "state": "Karnataka",
  "pincode": "560001",
  "country": "India"
}
```
Response `201 Created`:
```json
{
  "success": true,
  "message": "Address saved.",
  "data": {
    "id": 1,
    "fullName": "Jane Doe",
    "phone": "9876543210",
    "addressLine1": "123 MG Road",
    "addressLine2": "Apt 4B",
    "city": "Bangalore",
    "state": "Karnataka",
    "pincode": "560001",
    "country": "India"
  }
}
```

### Checkout (USER)

**POST /api/orders/checkout**
```json
{
  "addressId": 1
}
```
Response `201 Created`:
```json
{
  "success": true,
  "message": "Order placed successfully.",
  "data": {
    "id": 1,
    "userId": 2,
    "userEmail": "jane@example.com",
    "status": "PLACED",
    "totalAmount": 5999.98,
    "deliveryAddress": {
      "id": 1,
      "fullName": "Jane Doe",
      "phone": "9876543210",
      "addressLine1": "123 MG Road",
      "city": "Bangalore",
      "state": "Karnataka",
      "pincode": "560001",
      "country": "India"
    },
    "orderItems": [
      {
        "id": 1,
        "productId": 1,
        "productName": "Wireless Headphones",
        "quantity": 2,
        "unitPrice": 2999.99,
        "subtotal": 5999.98
      }
    ],
    "createdAt": "2026-12-30T10:20:00"
  }
}
```

### Enable / Disable Product (ADMIN)

**PATCH /api/admin/products/1/status**
```json
{
  "enabled": false
}
```

### Update Inventory (ADMIN)

**PUT /api/admin/inventory/1**
```json
{
  "quantity": 100
}
```

### Update User Role (SUPER_ADMIN)

**PUT /api/super-admin/users/2/role**
```json
{
  "roleName": "ADMIN"
}
```

---

## Postman Testing Instructions

### Step 1 — Import and set up an environment

1. Open Postman → click **Environments** → **Add**.
2. Add two variables:
   - `base_url` = `http://localhost:8080`
   - `token` = *(leave blank — set automatically after login)*

### Step 2 — Register and login

1. **Register**: `POST {{base_url}}/api/auth/register` with the register JSON body.
2. **Login as SUPER_ADMIN**: `POST {{base_url}}/api/auth/login`  
   Body: `{ "email": "superadmin@productorder.com", "password": "SuperAdmin@123" }`
3. Copy the `token` value from the response.
4. In the environment, paste the token into the `token` variable.

### Step 3 — Authorize requests

For every protected request:

1. Go to the **Authorization** tab.
2. Select **Bearer Token**.
3. Enter `{{token}}`.

Alternatively, set this once at the **Collection** level and all requests inherit it.

### Step 4 — Recommended testing order

```
1.  POST   /api/auth/register                        (register a user)
2.  POST   /api/auth/login                           (login as super admin, copy token)
3.  POST   /api/super-admin/categories               (create a category)
4.  POST   /api/admin/products                       (create a product)
5.  GET    /api/products                             (verify product is visible)
6.  GET    /api/admin/inventory                      (check stock)
7.  PUT    /api/admin/inventory/{productId}          (update stock)
8.  POST   /api/auth/login  (as registered USER)     (get user token)
9.  POST   /api/addresses                            (add delivery address)
10. GET    /api/addresses                            (verify address)
11. POST   /api/cart/items                           (add product to cart)
12. GET    /api/cart                                 (view cart)
13. PUT    /api/cart/items/{itemId}                  (update quantity)
14. DELETE /api/cart/items/{itemId}                  (remove item — optional)
15. POST   /api/cart/items                           (add item back)
16. POST   /api/orders/checkout                      (place order)
17. GET    /api/orders/my-orders                     (view own orders)
18. GET    /api/super-admin/orders                   (login as super admin, view all)
19. PATCH  /api/admin/products/{id}/status           (disable a product)
20. PUT    /api/super-admin/users/{id}/role          (promote user to ADMIN)
```

### Step 5 — Test error scenarios

| Scenario                            | Expected HTTP |
|-------------------------------------|:-------------:|
| Login with wrong password           | 401           |
| Access /api/cart without token      | 401           |
| USER accesses /api/admin/products   | 403           |
| Checkout with empty cart            | 400           |
| Order quantity > available stock    | 422           |
| Add product from disabled category  | 422           |
| Register with existing email        | 409           |
| Get non-existent product            | 404           |

---

## GitHub Upload Instructions

### Step 1 — Create a .gitignore

Create a file named `.gitignore` in the project root with:

```
target/
*.class
*.jar
*.war
.idea/
*.iml
.vscode/
.env
*.log
```

### Step 2 — Initialise a local Git repository

```bash
cd ProductOrder
git init
git add .
git commit -m "Initial commit: Product Management & Order Processing System"
```

### Step 3 — Create a repository on GitHub

1. Go to https://github.com/new
2. Name the repository (e.g., `product-order-system`).
3. Leave it **empty** (no README, no .gitignore from GitHub).
4. Click **Create repository**.

### Step 4 — Push to GitHub

```bash
git remote add origin https://github.com/<your-username>/product-order-system.git
git branch -M main
git push -u origin main
```

### Step 5 — Verify

Open `https://github.com/<your-username>/product-order-system` and confirm all files are present.

> **Security reminder:** `application.properties` contains your database password.  
> Never commit real credentials. Use environment variables or a secrets manager in production.  
> For this assignment submission, the placeholder values in `application.properties` are safe to commit.

---

## Notes

- `spring.jpa.hibernate.ddl-auto=update` creates/updates tables automatically in development. For production, switch to `validate` and use a migration tool like Flyway.
- The JWT secret in `application.properties` is a placeholder hex string. Replace it with a securely generated 256-bit Base64 key before deploying.
- All API responses follow a consistent `{ success, message, data }` envelope via the generic `ApiResponse<T>` class.
