# 💳 Distributed Payment Service

A production-grade payment processing backend built with Spring Boot, implementing real-world fintech patterns including idempotency, distributed rate limiting, JWT authentication, and Redis caching.

---

## 🏗️ Architecture

```
Client
  │
  ▼
JwtAuthFilter ──► RateLimitFilter
  │                     │
  ▼                     ▼
Spring Security    Bucket4j + Redis
  │
  ▼
┌─────────────────────────────────────┐
│           Controllers               │
│  AuthController  AccountController  │
│  PaymentController  LogController   │
└─────────────────────────────────────┘
  │
  ▼
┌─────────────────────────────────────┐
│             Services                │
│  AuthService     AccountServices    │
│  PaymentService  JwtService         │
│  RateLimiterService                 │
│  CustomUserDetailsService           │
└─────────────────────────────────────┘
  │                    │
  ▼                    ▼
MongoDB             Redis
(accounts,          (cache, rate limiting,
 transactions)       refresh tokens)
```

---

## ✨ Features

- **JWT Authentication** — stateless access + refresh token flow with Redis-backed revocation
- **Idempotency Keys** — exactly-once transaction semantics, prevents duplicate charges
- **Distributed Rate Limiting** — Bucket4j token-bucket algorithm per user per endpoint via Redis
- **Optimistic Locking** — `@Version`-based conflict detection with 3-attempt retry loop for concurrent transactions
- **Redis Caching** — `@Cacheable` / `@CachePut` / `@CacheEvict` with coordinated invalidation across namespaces
- **Role-Based Access Control** — `ROLE_USER` / `ROLE_ADMIN` via Spring Security
- **Global Exception Handling** — structured JSON error responses for all error types
- **Bean Validation** — `@Valid` + Jakarta validation on all request DTOs

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.5.13 |
| Database | MongoDB |
| Cache / Rate Limit / Sessions | Redis |
| Auth | JWT (jjwt 0.13.0) |
| Rate Limiting | Bucket4j 8.18.0 |
| Redis Client | Lettuce |
| Security | Spring Security |
| Build | Maven |
| Testing | JUnit 5 + Mockito + Apache JMeter |
| API Documentation | Springdoc OpenAPI 2.8.6 |
| Containerization | Docker + Docker Compose |

---

## 🚀 Getting Started

### Prerequisites
- Docker + Docker Compose
- Java 21
- Maven 3.9+

### Run with Docker Compose

```bash
git clone https://github.com/yourusername/payment-service.git
cd payment-service
docker-compose up --build
```

App starts at `http://localhost:8081`

### Run Locally

Make sure MongoDB and Redis are running locally, then:

```bash
mvn clean install
mvn spring-boot:run
```

---

## 📡 API Endpoints

### Auth
| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/auth/signup` | Public | Register new account |
| POST | `/auth/login` | Public | Login, returns JWT tokens |
| POST | `/auth/refresh` | Public | Refresh access token |
| POST | `/auth/logout` | Bearer | Logout, invalidates refresh token |

### Account
| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/account/me` | Bearer | Get current user account |
| GET | `/account/{id}` | Bearer | Get account by ID |
| PUT | `/account/credit` | Bearer | Deposit money |
| PUT | `/account/debit` | Bearer | Withdraw money |
| PUT | `/account/update` | Bearer | Update account |
| DELETE | `/account` | Bearer | Delete account |

### Payment
| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/payment/transfer` | Bearer | Transfer between accounts |

### Logs
| Method | Endpoint | Auth | Description |
|---|---|---|---|
| GET | `/log` | Admin | View application logs |

---

## 🔐 Authentication Flow

```
POST /auth/login
  → returns { accessToken (1hr), refreshToken (7days) }

All protected requests:
  → Header: Authorization: Bearer {accessToken}

When access token expires:
POST /auth/refresh
  → body: { "refreshToken": "..." }
  → returns new accessToken

POST /auth/logout
  → deletes refresh token from Redis
  → access token expires naturally after 1hr
```

---

## 🛡️ Rate Limiting

Requests are rate-limited per user per endpoint using Bucket4j token-bucket algorithm:

| Endpoint | Limit |
|---|---|
| `/payment/transfer` | 5 req / min |
| `/account/debit` | 5 req / min |
| `/account/credit` | 5 req / min |
| All others | 5 req / 10 min |

Exceeded limit returns:
```json
{
  "error": "Rate limit exceeded",
  "retryAfter": 60
}
```

---

## 🔄 Idempotency

All transaction endpoints accept a `key` field. Sending the same key twice returns the original transaction without re-processing:

```json
{
  "key": "unique-transaction-id",
  "accountId": "...",
  "amount": 100
}
```

States handled:
- `SUCCESS` → returns cached result
- `PENDING` → rejects with "already in progress"
- `FAILED` → allows retry with same key

---

## 📁 Project Structure

```
src/main/java/com/piyush/miniPaymentService/
├── component/
│   ├── JwtAuthenticationFilter.java      # JWT token validation filter
│   └── RateLimitFilter.java              # Rate limiting filter
├── config/
│   ├── CacheConfig.java                  # Redis cache configuration
│   ├── RateLimiterConfig.java            # Bucket4j rate limiter setup
│   └── SecurityConfig.java               # Spring Security configuration
├── controller/
│   ├── AuthenticationController.java     # Auth endpoints (login, signup, refresh, logout)
│   ├── AccountController.java            # Account operations (CRUD)
│   ├── PaymentController.java            # Payment transfers
│   └── LogController.java                # Application logs (admin only)
├── dto/
│   ├── requests/
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── UpdateRequest.java
│   │   ├── TransferRequest.java
│   │   ├── CreditRequest.java
│   │   └── DebitRequest.java
│   └── responses/
│       └── AuthResponse.java             # Login/refresh response with tokens
├── entities/
│   ├── Account.java                      # Account entity with @Version for optimistic locking
│   ├── Transaction.java                  # Transaction record with idempotency key
│   └── Role.java                         # User roles enum
├── exception/
│   ├── GlobalExceptionHandler.java       # Centralized exception handling
│   ├── BadRequestHandler.java            # 400 errors
│   └── ResourceNotFoundHandler.java      # 404 errors
├── repository/
│   ├── AccountRepository.java            # MongoDB account queries
│   └── TransactionRepository.java        # MongoDB transaction queries
├── services/
│   ├── AccountServices.java              # Account business logic
│   ├── AuthService.java                  # Authentication & token management
│   ├── JwtService.java                   # JWT token generation/validation
│   ├── PaymentService.java               # Payment transfer logic
│   ├── RateLimiterService.java           # Rate limit enforcement
│   └── CustomUserDetailsService.java     # User details for Spring Security
└── MiniPaymentServiceApplication.java    # Main Spring Boot application

src/test/java/com/piyush/miniPaymentService/
├── AccountServiceTests.java              # Unit tests (JUnit 5 + Mockito)
└── MiniPaymentServiceApplicationTests.java
```

---

## ⚙️ Configuration

```properties
# Server
server.port=8081

# JWT
security.jwt.expiration-time=3600000       # 1 hour
security.jwt.refresh-expiration=604800000  # 7 days
security.jwt.secret-key=<your-secret-key>

# MongoDB
spring.data.mongodb.uri=mongodb://localhost:27017/paymentservice

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Cache TTL
spring.cache.redis.time-to-live=60000      # 1 minute
spring.cache.type=redis
```

---

## 📚 API Documentation

Interactive API docs with Swagger UI:

**Swagger UI** — try all endpoints with auto-generated docs:
```
http://localhost:8081/swagger-ui/index.html
```

**OpenAPI JSON Spec** — machine-readable API specification:
```
http://localhost:8081/v3/api-docs
```

All endpoints are auto-documented with request/response schemas, examples, and validation rules.

---

## 🧪 Testing

### Postman API Testing

Import the collection and environment from `/postman` folder:

1. Run **Signup** to create an account
2. Run **Login** — tokens auto-save to environment variables
3. Run **Get My Account** — account ID auto-saves
4. All other requests use `{{access_token}}` and `{{account_id}}` automatically

### Load Testing with Apache JMeter

Load tested under two scenarios:

**Test 1: Sustained Load (10 concurrent users, 10s ramp-up)**

| Metric | Result |
|---|---|
| Total Requests | 250 |
| Success Rate | 64% |
| Rate Limited (429) | 91 requests |
| Avg Response Time | 78ms |
| Max Response Time | 480ms |



**Test 2: Spike Load (20 concurrent users, instant)**

| Metric | Result |
|---|---|
| Total Requests | 200 |
| Success Rate | 52% |
| Rate Limited (429) | 95 requests |
| Avg Response Time | 170ms |
| Max Response Time | 347ms |

**Conclusion**: API handles concurrent load gracefully with rate limiting engaged. No crashes, no data loss.

### Unit Testing with JUnit 5 + Mockito

5 test cases for core account operations:

- **testFindByUsername** — retrieve account by username
- **createAccountSuccess_Test** — account creation with password encoding
- **testWithdrawMoney_success** — debit with idempotency key handling
- **testDepositMoney_success** — credit with idempotency key handling
- **testUpdateAccount_success** — update username
- **testDeleteAccount_success** — delete account

Run tests: `mvn test`

---

## 📌 Key Design Decisions

**Why optimistic locking over pessimistic?**       
Pessimistic locking holds DB locks for the duration of a transaction, hurting throughput. Optimistic locking detects conflicts only on write, retrying on failure — better for high-concurrency payment scenarios.

**Why Redis for refresh tokens?**  
Storing refresh tokens in Redis with TTL allows instant revocation on logout. Without a store, tokens are valid until natural expiry regardless of logout.

**Why Bucket4j over raw Redis INCR?**  
Raw INCR has race conditions between check and decrement. Bucket4j uses atomic CAS Lua scripts, ensuring thread-safe token consumption across multiple app instances.

**Why idempotency keys?**  
Network failures can cause clients to retry requests. Without idempotency keys, a retry would create duplicate transactions. The key ensures exactly-once processing regardless of retries.

**Why separate LogController?**  
Admin-only endpoint for monitoring. Kept separate from account operations to maintain clear separation of concerns and security boundaries.


## 👤 Author

Built by [Piyush Mishra](https://github.com/ichikawa013)