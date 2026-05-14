# Quick Start Guide - InstaBuy Microservices

## 🚀 5-Minute Quick Start

### Prerequisites
- Java 17+ installed
- Maven 3.8+ installed
- MySQL 8.0 running

### Step 1: Clone/Navigate to Project
```bash
cd InstaBuy
```

### Step 2: Setup MySQL
```bash
mysql -u root -p < init-databases.sql
```

### Step 3: Build All Services
```bash
mvn clean install
```

### Step 4: Start Services (3 Terminals)

**Terminal 1 - Order Service:**
```bash
cd order-service
mvn spring-boot:run
# Runs on http://localhost:8081
```

**Terminal 2 - Inventory Service:**
```bash
cd inventory-service
mvn spring-boot:run
# Runs on http://localhost:8082
```

**Terminal 3 - Payment Service:**
```bash
cd payment-service
mvn spring-boot:run
# Runs on http://localhost:8083
```

### Step 5: Test the Services

Create a product:
```bash
curl -X POST http://localhost:8082/api/inventory/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "TEST-001",
    "name": "Test Product",
    "price": 99.99,
    "quantityInStock": 100,
    "reorderLevel": 10
  }'
```

Create an order:
```bash
curl -X POST http://localhost:8081/api/orders/create \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "productId": 1,
    "quantity": 1,
    "totalAmount": 99.99
  }'
```

Process payment:
```bash
curl -X POST http://localhost:8083/api/payments/process \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "customerId": 1,
    "amount": 99.99,
    "paymentGateway": "STRIPE",
    "paymentMethod": "CREDIT_CARD"
  }'
```

✅ All systems operational!

---

## 🐳 Docker Quick Start

### Prerequisites
- Docker & Docker Compose installed

### Run with Docker
```bash
docker-compose up -d
```

### Check Status
```bash
docker-compose ps
docker-compose logs -f
```

### Stop Services
```bash
docker-compose down
```

---

## 📁 Project Files

| File | Purpose |
|------|---------|
| **pom.xml** | Parent Maven configuration |
| **docker-compose.yml** | Multi-container orchestration |
| **init-databases.sql** | Database initialization |
| **README.md** | Complete documentation |
| **SETUP.md** | Detailed setup guide |
| **API_TESTING.md** | API examples and testing |
| **quick_start.md** | This file |

---

## 🛠️ Services Overview

| Service | Port | Database | Purpose |
|---------|------|----------|---------|
| **Order Service** | 8081 | instabuy_order | Order management |
| **Inventory Service** | 8082 | instabuy_inventory | Stock management |
| **Payment Service** | 8083 | instabuy_payment | Payment processing |
| **MySQL** | 3306 | 3 databases | Data persistence |

---

## 📊 Project Statistics

- **Total Java Classes**: 40+
- **Configuration Files**: 5
- **Database Tables**: 6
- **REST Endpoints**: 21
- **Lines of Code**: 3000+

---

## 🔑 Key Technologies

✓ Spring Boot 3.1.5
✓ Spring Data JPA
✓ MySQL 8.0
✓ Maven 3.8+
✓ Docker & Docker Compose
✓ REST APIs
✓ Lombok
✓ Stripe API
✓ PayPal Checkout SDK

---

## 📝 API Quick Reference

### Order Service
```
POST   /api/orders/create           # Create order
GET    /api/orders/{id}              # Get order
GET    /api/orders/customer/{id}     # Get customer orders
PUT    /api/orders/{id}/status       # Update status
DELETE /api/orders/{id}/cancel       # Cancel order
```

### Inventory Service
```
POST   /api/inventory/products       # Create product
GET    /api/inventory/products/{id}  # Get product
GET    /api/inventory/products       # List products
GET    /api/inventory/check-availability  # Check stock
POST   /api/inventory/reserve        # Reserve stock
POST   /api/inventory/release        # Release stock
```

### Payment Service
```
POST   /api/payments/process         # Process payment
GET    /api/payments/{id}            # Get payment
GET    /api/payments/order/{id}      # Get order payment
GET    /api/payments/customer/{id}   # Get customer payments
POST   /api/payments/{id}/refund     # Refund payment
```

---

## ⚠️ Common Issues & Solutions

### Issue: Port Already in Use
```bash
# Windows
netstat -ano | findstr :8081
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :8081
kill -9 <PID>
```

### Issue: MySQL Connection Failed
```bash
# Check MySQL is running
mysql -u root -p -e "SELECT VERSION();"

# Restart MySQL
# Windows: net restart MySQL80
# Mac: brew services restart mysql
# Linux: sudo systemctl restart mysql
```

### Issue: Maven Build Failure
```bash
# Clean and rebuild
mvn clean install -U

# Check Java version
java -version  # Should be 17+
```

---

## 🧪 Running Tests

```bash
# All tests
mvn clean test

# Specific module
mvn test -pl order-service

# With coverage
mvn clean test jacoco:report
```

---

## 📚 Documentation Files

1. **README.md** - Complete project overview and architecture
2. **SETUP.md** - Installation and configuration guide
3. **API_TESTING.md** - API endpoints with cURL examples
4. **quick_start.md** - This 5-minute quick start

---

## 🎯 Next Steps

1. ✅ Start services
2. ✅ Test API endpoints
3. ✅ Create products
4. ✅ Place orders
5. ✅ Process payments
6. → Add authentication
7. → Deploy to production

---

## 💬 Getting Help

- Check **README.md** for architecture details
- See **API_TESTING.md** for endpoint examples
- Review **SETUP.md** for configuration help

---

**Happy coding! 🚀**
