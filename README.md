# Bank Microservices

Spring Boot banking platform split into independent services with service discovery, API gateway, JWT security, database-per-service persistence, and seeded test data.

## Services

- `discovery-server`: Eureka registry for service discovery.
- `api-gateway`: Single entry point for authentication and banking APIs.
- `auth-service`: User login and JWT token generation.
- `account-service`: Customer accounts and credit card bill details.
- `payee-service`: Beneficiary management.
- `transaction-service`: Money transfer and credit card bill payment orchestration.

## Microservice Patterns Used

- API Gateway
- Service Discovery
- Database per Service
- Synchronous service-to-service calls with OpenFeign
- Circuit Breaker with Resilience4j
- Externalized edge routing

## Test Users

- `alice / password` mapped to customer `CUST1001`
- `bob / password` mapped to customer `CUST1002`

## Main Endpoints

1. `POST /api/auth/token`
2. `GET /api/accounts`
3. `GET /api/accounts/{accountNumber}`
4. `GET /api/payees`
5. `POST /api/payees`
6. `POST /api/transactions/transfer`
7. `POST /api/transactions/credit-bill`

## Database Design

### auth-service

- `bank_users(id, username, password, role, customer_id, enabled)`

### account-service

- `accounts(id, customer_id, account_number, account_type, balance, currency, status)`
- `credit_cards(id, customer_id, card_number, available_limit, outstanding_bill, due_date, status)`

### payee-service

- `payees(id, customer_id, nickname, bank_name, beneficiary_account_number, ifsc_code, created_at)`

### transaction-service

- `transactions(id, reference_number, customer_id, transaction_type, source_account_number, target_account_number, amount, remarks, status, created_at)`

## Run Order

1. Start `discovery-server`
2. Start `auth-service`, `account-service`, `payee-service`, `transaction-service`
3. Start `api-gateway`

## Authentication

Request token:

```bash
curl -X POST http://localhost:8080/api/auth/token \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"password"}'
```

Use the JWT in downstream calls:

```bash
curl http://localhost:8080/api/accounts \
  -H "Authorization: Bearer <token>"
```
