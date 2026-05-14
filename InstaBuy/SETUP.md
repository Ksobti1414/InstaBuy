# E-Commerce Microservices Setup Guide

## Prerequisites Installation

### 1. Install Java 17
- Download from: https://www.oracle.com/java/technologies/downloads/
- Set JAVA_HOME environment variable
- Verify: `java -version`

### 2. Install Maven
- Download from: https://maven.apache.org/download.cgi
- Set M2_HOME environment variable
- Verify: `mvn -version`

### 3. Install MySQL 8.0
- Download from: https://www.mysql.com/downloads/
- Create databases using init-databases.sql script
- Start MySQL service

### 4. Install Docker (Optional)
- Download from: https://www.docker.com/products/docker-desktop
- Verify: `docker --version` and `docker-compose --version`

## Project Setup

### Step 1: Build All Services
```bash
cd InstaBuy
mvn clean install
```

### Step 2: Create Databases
Import init-databases.sql into MySQL:
```bash
mysql -u root -p < init-databases.sql
```

### Step 3: Start Services (Local Development)
Open 3 terminals:

**Terminal 1 - Order Service:**
```bash
cd order-service
mvn spring-boot:run
```

**Terminal 2 - Inventory Service:**
```bash
cd inventory-service
mvn spring-boot:run
```

**Terminal 3 - Payment Service:**
```bash
cd payment-service
mvn spring-boot:run
```

### Step 4: Test Services
```bash
# Test Order Service
curl http://localhost:8081/api/orders

# Test Inventory Service
curl http://localhost:8082/api/inventory/products

# Test Payment Service
curl http://localhost:8083/api/payments
```

## Docker Deployment

### Using Docker Compose

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild images
docker-compose build --no-cache
```

## Configuration Files

### Order Service
- Location: `order-service/src/main/resources/application.yml`
- Port: 8081
- Database: instabuy_order

### Inventory Service
- Location: `inventory-service/src/main/resources/application.yml`
- Port: 8082
- Database: instabuy_inventory

### Payment Service
- Location: `payment-service/src/main/resources/application.yml`
- Port: 8083
- Database: instabuy_payment

## Integration with Payment Gateways

### Stripe Setup
1. Create account at https://stripe.com
2. Get API keys from dashboard
3. Update `stripe.api.key` in payment-service/application.yml
4. Uncomment Stripe integration code in StripePaymentGateway.java

### PayPal Setup
1. Create account at https://developer.paypal.com
2. Get credentials from sandbox
3. Update `paypal.client.id` and `paypal.client.secret`
4. Uncomment PayPal integration code in PayPalPaymentGateway.java

## Project Structure

```
InstaBuy/
├── common-service/                 # Shared DTOs, Exceptions, Constants
│   ├── src/main/java/
│   │   └── com/instabuy/common/
│   │       ├── dto/               # Data Transfer Objects
│   │       ├── exception/         # Custom Exceptions
│   │       └── constant/          # Status Constants
│   └── pom.xml
│
├── order-service/                  # Order Management
│   ├── src/main/java/
│   │   └── com/instabuy/order/
│   │       ├── entity/            # Order, OrderItem
│   │       ├── repository/        # OrderRepository, OrderItemRepository
│   │       ├── service/           # OrderService
│   │       ├── controller/        # OrderController
│   │       └── OrderServiceApplication.java
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── inventory-service/              # Stock Management
│   ├── src/main/java/
│   │   └── com/instabuy/inventory/
│   │       ├── entity/            # Product, StockMovement
│   │       ├── repository/        # ProductRepository, StockMovementRepository
│   │       ├── service/           # InventoryService
│   │       ├── controller/        # InventoryController
│   │       └── InventoryServiceApplication.java
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── payment-service/                # Payment Processing
│   ├── src/main/java/
│   │   └── com/instabuy/payment/
│   │       ├── entity/            # Payment
│   │       ├── repository/        # PaymentRepository
│   │       ├── gateway/           # Stripe, PayPal implementations
│   │       ├── service/           # PaymentService
│   │       ├── controller/        # PaymentController
│   │       └── PaymentServiceApplication.java
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── docker-compose.yml              # Container orchestration
├── init-databases.sql              # Database initialization
├── pom.xml                         # Parent POM
├── README.md                       # Project documentation
├── SETUP.md                        # Setup instructions (this file)
└── .gitignore                      # Git ignore rules
```

## Troubleshooting

### MySQL Connection Issues
```bash
# Check MySQL is running
mysql -u root -p -e "SELECT VERSION();"

# Reset MySQL password if needed
mysqld --skip-grant-tables
# In another terminal:
mysql -u root
> FLUSH PRIVILEGES;
> ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';
```

### Port Already in Use
```bash
# Check which process uses port
lsof -i :8081
lsof -i :8082
lsof -i :8083

# Kill process (Windows)
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

### Maven Build Fails
```bash
# Clean and rebuild
mvn clean

# Force update dependencies
mvn -U clean install

# Check Java version
java -version  # Should be 17 or higher
```

### Docker Issues
```bash
# Check Docker is running
docker ps

# View container logs
docker logs <container-name>

# Rebuild everything
docker-compose down -v
docker-compose build --no-cache
docker-compose up -d
```

## Verification Checklist

- [ ] Java 17+ installed
- [ ] Maven 3.8+ installed
- [ ] MySQL 8.0 installed and running
- [ ] Databases created
- [ ] All services built successfully
- [ ] Order Service running on 8081
- [ ] Inventory Service running on 8082
- [ ] Payment Service running on 8083
- [ ] Can reach API endpoints
- [ ] Database tables created automatically

## Running Tests

```bash
# Run all tests
mvn clean test

# Run specific test class
mvn test -Dtest=OrderServiceTest

# Run tests with coverage
mvn clean test jacoco:report

# View coverage report
# Open: target/site/jacoco/index.html
```

## Performance Optimization Tips

1. **Connection Pooling**: Configure HikariCP in application.yml
2. **Caching**: Add Redis for frequently accessed data
3. **Indexing**: Database indexes are already created
4. **Async Processing**: Use @Async for long-running operations
5. **Load Balancing**: Deploy multiple instances behind load balancer

## Next Steps

1. Run the services locally
2. Test API endpoints using Postman or cURL
3. Integrate payment gateways (Stripe/PayPal)
4. Add authentication and authorization
5. Implement API Gateway
6. Add service discovery
7. Set up monitoring and logging
8. Deploy to production

---

For more details, see README.md
