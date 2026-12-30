# ProductOrder – Product Management & Order Processing System

## Project Overview

ProductOrder is a backend application developed using Java Spring Boot and MySQL. It provides product management, inventory management, shopping cart and order processing functionality with role-based access control.

The system supports three roles: USER, ADMIN and SUPER_ADMIN.

## Technologies Used

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- Spring Security
- REST APIs
- Postman

## User Roles and Responsibilities

### 1. USER
- Register and login.
- View products by category.
- Add, update and remove cart items.
- Add delivery addresses.
- Place orders.
- View personal orders.

### 2. ADMIN
- Add and update products.
- Manage product prices.
- Manage inventory.
- Enable or disable products.
- Assign product categories.

### 3. SUPER ADMIN
- All ADMIN permissions.
- Manage users and roles.
- Manage categories.
- View all orders.

## Main Features

- Role-based access control.
- Product and category management.
- Shopping cart management.
- Inventory validation during checkout.
- Automatic stock reduction after successful orders.
- Order processing.
- Input validation.
- Custom exception handling.
- Global exception handling.

## Database Configuration

Database Name: `product_order_db`

### MySQL Setup

1. Open MySQL Workbench.
2. Create a database:

```sql
CREATE DATABASE product_order_db;
```

3. Update your `application.properties` file with your MySQL username and password.

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/product_order_db
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

Use the actual configuration from your project.

## Database Tables

The application uses the following main tables:

1. users
2. roles
3. products
4. categories
5. inventory
6. cart
7. cart_items
8. orders
9. order_items
10. addresses

## How to Run the Project

1. Clone the repository.
2. Open the project in VS Code or IntelliJ IDEA.
3. Configure MySQL.
4. Update database credentials.
5. Install Maven dependencies.
6. Run the Spring Boot application.

## API Testing

Use Postman to test the REST APIs.

API categories include:

- Authentication APIs
- Product APIs
- Category APIs
- Cart APIs
- Address APIs
- Inventory APIs
- Order APIs
- User Management APIs

Refer to the actual controller mappings in the source code for the complete endpoint list.

## Project Structure

```text
ProductOrder/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/productorder/app/
│   │   │       ├── controller/
│   │   │       ├── service/
│   │   │       ├── repository/
│   │   │       ├── entity/
│   │   │       ├── dto/
│   │   │       ├── exception/
│   │   │       └── config/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md

```

## Author

Diksha Sunil Pednekar

Java | Spring Boot | MySQL Project

## Assignment

Round-2 Assignment: Product Management & Order Processing System