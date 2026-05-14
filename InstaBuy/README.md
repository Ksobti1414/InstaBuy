# InstaBuy E-Commerce Microservices Architecture

A comprehensive microservices-based e-commerce platform built with Spring Boot, REST APIs, MySQL, and Docker.

## 📋 Project Overview

InstaBuy is designed to handle complex e-commerce operations through independent, scalable microservices:

- **Order Service** (Port 8081) - Manages order lifecycle
- **Inventory Service** (Port 8082) - Handles stock management  
- **Payment Service** (Port 8083) - Processes payments via multiple gateways

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      Client Application                     │
└──────┬─────────────────┬──────────────────┬─────────────────┘
       │                 │                  │
       ▼                 ▼                  ▼
  Order Service    Inventory Service   Payment Service
     (8081)            (8082)             (8083)
       │                 │                  │
       └─────────────────┴──────────────────┘
                     │
                     ▼
              MySQL Database
            (3 Databases - ACID)
```

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Docker & Docker Compose (optional)

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/instabuy.git
cd instabuy
```

2. **Set up MySQL databases**

```sql
CREATE DATABASE instabuy_order;
CREATE DATABASE instabuy_inventory;
CREATE DATABASE instabuy_payment;
```

3. **Build the project**
```bash
mvn clean install
```

4. **Run individual services**

```bash
# Terminal 1 - Order Service
cd order-service
mvn spring-boot:run

# Terminal 2 - Inventory Service
cd inventory-service
mvn spring-boot:run

# Terminal 3 - Payment Service
cd payment-service
mvn spring-boot:run
```

### Docker Setup

```bash
# Build and run all services with Docker Compose
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

## 📚 API Documentation

### Order Service

#### Create Order
```http
POST /api/orders/create
Content-Type: application/json

{
  "customerId": 1,
  "productId": 100,
  "quantity": 2,
  "totalAmount": 299.98
}

Response: 201 Created
{
  "status": 201,
  "message": "Order created successfully",
  "data": {
    "id": 1,
    "customerId": 1,
    "totalAmount": 299.98,
    "status": "PENDING",
    "paymentStatus": "PENDING"
  },
  "timestamp": 1684756800000
}
```

#### Get Order
```http
GET /api/orders/{orderId}

Response: 200 OK
```

#### Get Customer Orders
```http
GET /api/orders/customer/{customerId}

Response: 200 OK
```

#### Update Order Status
```http
PUT /api/orders/{orderId}/status?status=CONFIRMED

Response: 200 OK
```

#### Cancel Order
```http
DELETE /api/orders/{orderId}/cancel

Response: 200 OK
```

### Inventory Service

#### Create Product
```http
POST /api/inventory/products
Content-Type: application/json

{
  "sku": "PROD-001",
  "name": "Laptop",
  "description": "High-performance laptop",
  "price": 999.99,
  "quantityInStock": 50,
  "reorderLevel": 10
}

Response: 201 Created
```

#### Get Product
```http
GET /api/inventory/products/{productId}

Response: 200 OK
```

#### Check Availability
```http
GET /api/inventory/check-availability?productId=1&quantity=5

Response: 200 OK
true/false
```

#### Reserve Stock
```http
POST /api/inventory/reserve
Content-Type: application/json

{
  "productId": 1,
  "quantity": 5
}

Response: 200 OK
```

#### Release Stock
```http
POST /api/inventory/release
Content-Type: application/json

{
  "productId": 1,
  "quantity": 5
}

Response: 200 OK
```

### Payment Service

#### Process Payment
```http
POST /api/payments/process
Content-Type: application/json

{
  "orderId": 1,
  "customerId": 1,
  "amount": 299.98,
  "paymentGateway": "STRIPE",
  "paymentMethod": "CREDIT_CARD"
}

Response: 201 Created
{
  "status": 201,
  "message": "Payment processed successfully",
  "data": {
    "id": 1,
    "orderId": 1,
    "customerId": 1,
    "amount": 299.98,
    "paymentGateway": "STRIPE",
    "status": "SUCCESS",
    "transactionId": "stripe_1684756800_1234"
  }
}
```

#### Get Payment
```http
GET /api/payments/{paymentId}

Response: 200 OK
```

#### Get Payment by Order
```http
GET /api/payments/order/{orderId}

Response: 200 OK
```

#### Refund Payment
```http
POST /api/payments/{paymentId}/refund

Response: 200 OK
```

## 🔄 Service Communication Flow

### Order Placement Flow

1. **Client** creates an order via Order Service
2. **Order Service** checks inventory availability via Inventory Service
3. **Inventory Service** verifies stock and reserves items (ACID transaction)
4. **Order Service** creates order record
5. **Client** initiates payment via Payment Service
6. **Payment Service** processes payment using Stripe/PayPal
7. **Order Service** updates order status based on payment confirmation

### Stock Management

- **RESERVED**: Stock held for pending orders
- **CONFIRMED**: Stock permanently deducted after payment
- **RELEASED**: Stock returned to inventory if order is cancelled

## 💾 Database Schema

### Orders DB
```sql
- orders (id, customer_id, total_amount, status, payment_status, timestamps)
- order_items (id, order_id, product_id, quantity, price, sub_total)
```

### Inventory DB
```sql
- products (id, sku, name, price, quantity_in_stock, reorder_level)
- stock_movements (id, product_id, quantity_changed, movement_type, timestamps)
```

### Payments DB
```sql
- payments (id, order_id, customer_id, amount, gateway, method, status, transaction_id)
```

## 🔒 Transaction Management

All services use Spring Transaction Management with `@Transactional` annotations to ensure:
- **ACID Compliance**: Atomicity, Consistency, Isolation, Durability
- **Distributed Transactions**: Rollback on partial failures
- **Data Consistency**: Synchronized updates across services

Example:
```java
@Transactional
public Order createOrder(OrderRequest request) {
    // Check inventory - if fails, entire transaction rolls back
    // Create order
    // Reserve inventory - if fails, entire transaction rolls back
}
```

## 🔧 Configuration

### Order Service (application.yml)
```yaml
server.port: 8081
spring.datasource.url: jdbc:mysql://localhost:3306/instabuy_order
spring.datasource.username: root
spring.datasource.password: root
```

### Inventory Service
```yaml
server.port: 8082
spring.datasource.url: jdbc:mysql://localhost:3306/instabuy_inventory
```

### Payment Service
```yaml
server.port: 8083
spring.datasource.url: jdbc:mysql://localhost:3306/instabuy_payment
stripe.api.key: YOUR_STRIPE_API_KEY
paypal.client.id: YOUR_PAYPAL_CLIENT_ID
```

## 🛠️ Payment Gateway Integration

### Stripe Integration
```java
// Set your Stripe API key
Stripe.apiKey = "sk_test_YOUR_KEY";

// Create payment intent
PaymentIntent.create(params);
```

### PayPal Integration
```java
// Set PayPal credentials
APIContext apiContext = new APIContext(clientId, clientSecret, mode);

// Create and execute payment
Payment.create(apiContext);
```

## 📊 Service Ports

| Service | Port | Database |
|---------|------|----------|
| Order | 8081 | instabuy_order |
| Inventory | 8082 | instabuy_inventory |
| Payment | 8083 | instabuy_payment |

## 🧪 Testing

```bash
# Run all tests
mvn clean test

# Run tests for specific module
mvn test -pl order-service

# Run tests with coverage
mvn clean test jacoco:report
```

## 📦 Deployment

### Using Docker
```bash
# Build images
docker-compose build

# Start services
docker-compose up -d

# Stop services
docker-compose down
```

### Manual Deployment
```bash
# Build JAR files
mvn clean package

# Run each service
java -jar order-service/target/order-service-1.0.0.jar
java -jar inventory-service/target/inventory-service-1.0.0.jar
java -jar payment-service/target/payment-service-1.0.0.jar
```

## 🔍 Monitoring & Logging

Each service logs to console with configurable levels:
```yaml
logging.level.root: INFO
logging.level.com.instabuy: DEBUG
```

Monitor service health at:
- Order Service: `http://localhost:8081/actuator`
- Inventory Service: `http://localhost:8082/actuator`
- Payment Service: `http://localhost:8083/actuator`

## 🤝 Exception Handling

Global exception handling for:
- `ResourceNotFoundException` - Resource not found (404)
- `InsufficientStockException` - Low stock (400)
- `PaymentProcessingException` - Payment failed (400)

## 📝 API Response Format

All responses follow a standard format:
```json
{
  "status": 200,
  "message": "Success message",
  "data": { /* response data */ },
  "timestamp": 1684756800000
}
```

## 🚀 Future Enhancements

- [ ] Add API Gateway (Spring Cloud Gateway)
- [ ] Implement Service Discovery (Eureka)
- [ ] Add Circuit Breaker Pattern (Hystrix)
- [ ] Implement Event-Driven Architecture (Kafka)
- [ ] Add Caching Layer (Redis)
- [ ] Implement JWT Authentication
- [ ] Add Rate Limiting
- [ ] Implement Distributed Tracing (Sleuth/Zipkin)

## 📄 License

This project is licensed under the MIT License - see LICENSE file for details.

## 👥 Contributing

Contributions are welcome! Please follow these steps:
1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📞 Support

For issues, questions, or suggestions, please create an issue in the GitHub repository.

---

**Happy Coding! 🎉**
