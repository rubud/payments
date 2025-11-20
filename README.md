# Payment Service Application 

This is a simple Spring Boot application for creating, listing, and cancelling payments.
It uses Java 21, Maven, Spring Boot, Lombok, and an in-memory H2 database.


## Requirements
Java 21+
Maven 3.8+
(Optional) Postman or curl for testing

## Run the Application

Download dependencies + build project + start app:

```bash
mvn spring-boot:run
```

### When successful, you should see:

Tomcat started on port(s): 8080
Started PaymentServiceApplication

### The API is now available at:
http://localhost:8080

### Run tests:

```bash
mvn clean test
```

## Curl commands to test application: 

1️⃣ Create TYPE1 Payment EUR from Lithuania: 

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -H "X-Forwarded-For: 78.58.0.1" \
  -d '{
    "amount": 100,
    "currency": "EUR",
    "debtorIban": "DE123",
    "creditorIban": "DE999",
    "type": "TYPE1",
    "details": "Invoice no 1"
  }'
```

2️⃣ Create TYPE2 Payment USD from Germany:

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -H "X-Forwarded-For: 80.187.0.1" \
  -d '{
    "amount": 250,
    "currency": "USD",
    "debtorIban": "DE321",
    "creditorIban": "DE555",
    "type": "TYPE2"
  }'
```
3️⃣ Create TYPE3 Payment USD from US:

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -H "X-Forwarded-For: 8.8.8.8" \
  -d '{
    "amount": 500,
    "currency": "USD",
    "debtorIban": "US111",
    "creditorIban": "US555",
    "type": "TYPE3",
    "creditorBic": "ABCDEFGH"
  }'
```

4️⃣ List all active payments:

```bash
curl http://localhost:8080/api/payments
```

5️⃣ Get payment by ID:

```bash
curl http://localhost:8080/api/payments/<paymentId>
```

6️⃣ Cancel a payment:

```bash
curl -X POST http://localhost:8080/api/payments/<paymentId>/cancel
```

7️⃣ Filter active payments by amount: 

```bash
curl "http://localhost:8080/api/payments?minAmount=<minAmount>&maxAmount=<maxAmount>"
```

## 🧪 Test Errors

1️⃣ Missing required field → validation_failed

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "currency": "EUR",
    "debtorIban": "DE1",
    "creditorIban": "DE2",
    "type": "TYPE1",
    "details": "Test"
  }'
```

2️⃣ Negative amount → validation_failed

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": -10,
    "currency": "EUR",
    "debtorIban": "DE1",
    "creditorIban": "DE2",
    "type": "TYPE1",
    "details": "Test"
  }'
```

3️⃣ Blank @NotBlank field → validation_failed

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 10,
    "currency": "",
    "debtorIban": "DE1",
    "creditorIban": "DE2",
    "type": "TYPE1",
    "details": "Test"
  }'
```

4️⃣ Missing payment type → validation_failed

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 10,
    "currency": "EUR",
    "debtorIban": "DE1",
    "creditorIban": "DE2",
    "details": "Test"
  }'
```

5️⃣ Invalid payment type → validation_failed

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 10,
    "currency": "EUR",
    "debtorIban": "DE1",
    "creditorIban": "DE2",
    "type": "InvalidPaymentType",
    "details": "Test"
  }'
```

6️⃣ Wrong currency for payment type → bad_request

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 10,
    "currency": "USD",
    "debtorIban": "DE1",
    "creditorIban": "DE2",
    "type": "TYPE1",
    "details": "Test"
  }'
```

7️⃣ Missing BIC for TYPE3 → bad_request

```bash
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 200,
    "currency": "USD",
    "debtorIban": "US1",
    "creditorIban": "US2",
    "type": "TYPE3"
  }'
```

8️⃣ Payment not found → not_found

```bash
curl http://localhost:8080/api/payments/<nonExistantPaymentId>
```

```bash
curl -X POST http://localhost:8080/api/payments/<nonExistantPaymentId>/cancel
```

9️⃣ Cancel the same payment twice → bad_request
1. Create a payment
2. Cancel payment which was created on step 1.
3. Cancel payment which was created on step 1 again.

