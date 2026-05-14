# InstaBuy Microservices - API Test Guide

This guide contains cURL commands and examples for testing all API endpoints.

## Base URLs

- **Order Service**: `http://localhost:8081`
- **Inventory Service**: `http://localhost:8082`
- **Payment Service**: `http://localhost:8083`

---

## 🛒 ORDER SERVICE TESTS

### 1. Create an Order

```bash
curl -X POST http://localhost:8081/api/orders/create \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "productId": 100,
    "quantity": 2,
    "totalAmount": 299.98
  }'
```

**Expected Response**: `201 Created`
```json
{
  "status": 201,
  "message": "Order created successfully",
  "data": {
    "id": 1,
    "customerId": 1,
    "totalAmount": 299.98,
    "status": "PENDING",
    "paymentStatus": "PENDING",
    "createdAt": "2024-05-14T10:30:00",
    "updatedAt": "2024-05-14T10:30:00"
  },
  "timestamp": 1715675400000
}
```

### 2. Get Order Details

```bash
curl -X GET http://localhost:8081/api/orders/1 \
  -H "Accept: application/json"
```

**Expected Response**: `200 OK`

### 3. Get All Orders for a Customer

```bash
curl -X GET http://localhost:8081/api/orders/customer/1 \
  -H "Accept: application/json"
```

**Expected Response**: `200 OK` with list of orders

### 4. Update Order Status

```bash
curl -X PUT http://localhost:8081/api/orders/1/status?status=CONFIRMED \
  -H "Content-Type: application/json"
```

**Status Values**: 
- PENDING
- CONFIRMED
- SHIPPED
- DELIVERED
- CANCELLED
- PAYMENT_PENDING
- PAYMENT_FAILED

### 5. Cancel an Order

```bash
curl -X DELETE http://localhost:8081/api/orders/1/cancel \
  -H "Content-Type: application/json"
```

**Expected Response**: `200 OK` with updated order

---

## 📦 INVENTORY SERVICE TESTS

### 1. Create a Product

```bash
curl -X POST http://localhost:8082/api/inventory/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "LAPTOP-001",
    "name": "Gaming Laptop",
    "description": "High-performance gaming laptop with RTX 4090",
    "price": 2499.99,
    "quantityInStock": 50,
    "reorderLevel": 10
  }'
```

**Expected Response**: `201 Created`

### 2. Get Product Details

```bash
curl -X GET http://localhost:8082/api/inventory/products/100 \
  -H "Accept: application/json"
```

**Expected Response**: `200 OK`

### 3. List All Products

```bash
curl -X GET http://localhost:8082/api/inventory/products \
  -H "Accept: application/json"
```

**Expected Response**: `200 OK` with list of all products

### 4. Check Stock Availability

```bash
curl -X GET "http://localhost:8082/api/inventory/check-availability?productId=100&quantity=5" \
  -H "Accept: application/json"
```

**Expected Response**: `200 OK`
```
true  (if available)
false (if not available)
```

### 5. Reserve Stock

```bash
curl -X POST http://localhost:8082/api/inventory/reserve \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 100,
    "quantity": 2
  }'
```

**Expected Response**: `200 OK`
```json
{
  "status": 200,
  "message": "Stock reserved successfully",
  "data": "Reserved",
  "timestamp": 1715675400000
}
```

### 6. Release Stock (for cancelled orders)

```bash
curl -X POST http://localhost:8082/api/inventory/release \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 100,
    "quantity": 2
  }'
```

**Expected Response**: `200 OK`

### 7. Confirm Stock (after payment)

```bash
curl -X POST http://localhost:8082/api/inventory/confirm \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 100,
    "quantity": 2
  }'
```

**Expected Response**: `200 OK`

---

## 💳 PAYMENT SERVICE TESTS

### 1. Process Payment (Stripe)

```bash
curl -X POST http://localhost:8083/api/payments/process \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "customerId": 1,
    "amount": 299.98,
    "paymentGateway": "STRIPE",
    "paymentMethod": "CREDIT_CARD"
  }'
```

**Expected Response**: `201 Created`
```json
{
  "status": 201,
  "message": "Payment processed successfully",
  "data": {
    "id": 1,
    "orderId": 1,
    "customerId": 1,
    "amount": 299.98,
    "paymentGateway": "STRIPE",
    "paymentMethod": "CREDIT_CARD",
    "status": "SUCCESS",
    "transactionId": "stripe_1715675400_1234",
    "createdAt": "2024-05-14T10:30:00"
  },
  "timestamp": 1715675400000
}
```

### 2. Process Payment (PayPal)

```bash
curl -X POST http://localhost:8083/api/payments/process \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 2,
    "customerId": 2,
    "amount": 499.99,
    "paymentGateway": "PAYPAL",
    "paymentMethod": "PAYPAL_ACCOUNT"
  }'
```

### 3. Get Payment Details

```bash
curl -X GET http://localhost:8083/api/payments/1 \
  -H "Accept: application/json"
```

**Expected Response**: `200 OK`

### 4. Get Payment by Order ID

```bash
curl -X GET http://localhost:8083/api/payments/order/1 \
  -H "Accept: application/json"
```

**Expected Response**: `200 OK`

### 5. Get All Payments for Customer

```bash
curl -X GET http://localhost:8083/api/payments/customer/1 \
  -H "Accept: application/json"
```

**Expected Response**: `200 OK` with list of payments

### 6. Get Payments by Status

```bash
curl -X GET http://localhost:8083/api/payments/status/SUCCESS \
  -H "Accept: application/json"
```

**Status Values**:
- PENDING
- PROCESSING
- SUCCESS
- FAILED
- REFUNDED

### 7. Refund Payment

```bash
curl -X POST http://localhost:8083/api/payments/1/refund \
  -H "Content-Type: application/json"
```

**Expected Response**: `200 OK` with refunded payment

---

## 🔄 Complete Order Flow Example

### Step 1: Create Product
```bash
curl -X POST http://localhost:8082/api/inventory/products \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "PHONE-001",
    "name": "iPhone 15",
    "price": 999.99,
    "quantityInStock": 100,
    "reorderLevel": 20
  }'
```
Save the returned Product ID (e.g., 100)

### Step 2: Check Availability
```bash
curl -X GET "http://localhost:8082/api/inventory/check-availability?productId=100&quantity=1"
```
Should return `true`

### Step 3: Create Order
```bash
curl -X POST http://localhost:8081/api/orders/create \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "productId": 100,
    "quantity": 1,
    "totalAmount": 999.99
  }'
```
Save the returned Order ID (e.g., 1)

### Step 4: Process Payment
```bash
curl -X POST http://localhost:8083/api/payments/process \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "customerId": 1,
    "amount": 999.99,
    "paymentGateway": "STRIPE",
    "paymentMethod": "CREDIT_CARD"
  }'
```

### Step 5: Update Order Status
```bash
curl -X PUT http://localhost:8081/api/orders/1/status?status=CONFIRMED
```

### Step 6: Confirm Stock
```bash
curl -X POST http://localhost:8082/api/inventory/confirm \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 100,
    "quantity": 1
  }'
```

### Step 7: Verify Payment
```bash
curl -X GET http://localhost:8083/api/payments/order/1
```
Should show `status: SUCCESS`

---

## ⚠️ Error Scenarios

### 404 - Order Not Found
```bash
curl -X GET http://localhost:8081/api/orders/99999
```

Response:
```json
{
  "status": 404,
  "message": "Order not found",
  "data": null,
  "timestamp": 1715675400000
}
```

### 400 - Insufficient Stock
```bash
curl -X POST http://localhost:8081/api/orders/create \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "productId": 100,
    "quantity": 10000,
    "totalAmount": 9999999.99
  }'
```

Response:
```json
{
  "status": 400,
  "message": "Error creating order: Product not available in requested quantity",
  "data": null,
  "timestamp": 1715675400000
}
```

### 500 - Payment Processing Failed
Response:
```json
{
  "status": 500,
  "message": "Internal server error: Payment processing failed",
  "data": null,
  "timestamp": 1715675400000
}
```

---

## 📊 Performance Testing

Using Apache Bench:
```bash
# Test Order Service (100 requests, 10 concurrent)
ab -n 100 -c 10 http://localhost:8081/api/orders/1

# Test Inventory Service
ab -n 100 -c 10 http://localhost:8082/api/inventory/products
```

Using Wrk:
```bash
# Install: https://github.com/wg/wrk

# 100 connections, 4 threads, 30 second test
wrk -t4 -c100 -d30s http://localhost:8081/api/orders

# With custom script
wrk -t4 -c100 -d30s -s script.lua http://localhost:8081/api/orders
```

---

## 🧪 Testing with Postman

1. Download Postman from https://www.postman.com/downloads/
2. Import the collection (create from examples above)
3. Set environment variables:
   - `base_url_order` = `http://localhost:8081`
   - `base_url_inventory` = `http://localhost:8082`
   - `base_url_payment` = `http://localhost:8083`
4. Run tests

---

## 📝 Notes

- All timestamps are in Unix epoch format (milliseconds)
- HTTP Status Codes follow REST conventions
- All responses include status, message, data, and timestamp
- Empty data returns null
- Errors include detailed error messages

---

For more information, see README.md and SETUP.md
