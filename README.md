# Banking POC – Two-System Architecture (Spring Boot + React)

This POC simulates a simplified banking system with:
- **System 1 (Router)**: Validates requests and routes only Visa-like cards (starting with `4`) to System 2.
- **System 2 (Core)**: Validates card, authenticates PIN using **SHA-256**, processes **withdraw** and **topup**, persists to in‑memory **H2** DB, and exposes transaction monitoring APIs.
- **UI (React)**: Role-based views for **Super Admin** (all transactions) and **Customer** (balance, history, and top-up).

## Tech
- Java 17, Spring Boot 3.x, Spring Web, Spring Data JPA, H2
- React 18 (Vite)
- No real auth for the POC UI; *do not* log/store plaintext PINs.

---

## Quick Start

### 1) Boot System 2 (Core)
```bash
cd system2
./mvnw spring-boot:run     # or: mvn spring-boot:run
```
System 2 defaults to `http://localhost:8082`

### 2) Boot System 1 (Router)
```bash
cd system1
./mvnw spring-boot:run     # or: mvn spring-boot:run
```
System 1 defaults to `http://localhost:8081`

### 3) Boot UI
```bash
cd ui
npm install
npm run dev
```
Vite dev server defaults to `http://localhost:5173`

> If ports clash, adjust in `application.properties` and `ui/src/config.ts`.

---

## Example Cards (preloaded in System 2 H2)

| Card Number        | PIN  | Balance |
|--------------------|------|---------|
| 4000123412341234   | 1234 | 1000.00 |
| 4111111111111111   | 0000 | 500.00  |

> PINs are stored **hashed** with SHA-256; values above are only for testing the UI and curl examples.

---

## API – System 1 (Router) @ :8081

### `POST /transaction`
Body:
```json
{ "card_number":"4000123412341234", "pin":"1234", "amount": 50, "type":"withdraw" }
```
Responses:
- Routes to System 2 if card starts with `4`
- Otherwise declines with `"Card range not supported"`

### Validation in System 1
- `card_number`, `pin`, `amount`, and `type` are required
- `amount > 0`
- `type ∈ { "withdraw", "topup" }`

---

## API – System 2 (Core) @ :8082

### `POST /process`
Body:
```json
{ "card_number":"4000123412341234", "pin":"1234", "amount": 100, "type":"topup" }
```
Response shape:
```json
{
  "status":"APPROVED|DECLINED",
  "message":"...",
  "new_balance": 1100.0,
  "txn_id": 1
}
```

### `POST /cards/balance`
```json
{ "card_number":"4000123412341234", "pin":"1234" }
```

### `POST /cards/transactions`
```json
{ "card_number":"4000123412341234", "pin":"1234" }
```

### `GET /transactions` (Admin)
Returns all transactions.

> **Note:** In production, secure admin endpoints (Spring Security).

---

## curl / Postman Samples

```bash
# Successful TOPUP via System 1 (routes to System 2)
curl -X POST http://localhost:8081/transaction   -H "Content-Type: application/json"   -d '{"card_number":"4000123412341234","pin":"1234","amount":200,"type":"topup"}'

# Successful WITHDRAW via System 1
curl -X POST http://localhost:8081/transaction   -H "Content-Type: application/json"   -d '{"card_number":"4111111111111111","pin":"0000","amount":100,"type":"withdraw"}'

# Unsupported card range
curl -X POST http://localhost:8081/transaction   -H "Content-Type: application/json"   -d '{"card_number":"5555444433332222","pin":"1234","amount":10,"type":"topup"}'

# Admin view – all transactions (System 2)
curl http://localhost:8082/transactions

# Customer balance (System 2)
curl -X POST http://localhost:8082/cards/balance   -H "Content-Type: application/json"   -d '{"card_number":"4000123412341234","pin":"1234"}'

# Customer transactions (System 2)
curl -X POST http://localhost:8082/cards/transactions   -H "Content-Type: application/json"   -d '{"card_number":"4000123412341234","pin":"1234"}'
```

---

## Test Cases (Manual)

- ✅ Valid withdraw/top-up with correct card+PIN
- ❌ Invalid PIN → `"Invalid PIN"`
- ❌ Invalid card → `"Invalid card"`
- ❌ Insufficient balance (withdraw)
- ❌ Unsupported card range (System 1)
- ✅ Super Admin UI lists all transactions
- ✅ Customer UI shows own balance + history and can top-up

---

## Notes
- **Never** log/store plaintext PINs.
- PIN is hashed with SHA-256 in System 2. System 1 forwards to System 2 and does not persist anything.
- All data is in-memory H2 and resets on restart.
