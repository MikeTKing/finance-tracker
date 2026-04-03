# 💰 Finance Tracker API

A RESTful API for tracking personal income, expenses, and budgets — built with Spring Boot 3, Spring Security (JWT), and PostgreSQL.

---

## 🚀 Tech Stack

| Layer         | Technology                        |
|---------------|-----------------------------------|
| Framework     | Spring Boot 3.2                   |
| Language      | Java 17                           |
| Security      | Spring Security + JWT (jjwt)      |
| Database      | PostgreSQL + Spring Data JPA      |
| Validation    | Jakarta Bean Validation           |
| Documentation | SpringDoc OpenAPI (Swagger UI)    |
| Testing       | JUnit 5 + Mockito + MockMvc       |
| Build         | Maven                             |
| Container     | Docker + Docker Compose           |

---

## 📐 Architecture

```
src/main/java/com/financetracker/
├── config/           # Security & OpenAPI configuration
├── controller/       # REST controllers (Auth, Transaction, Budget)
├── dto/
│   ├── request/      # Incoming request bodies
│   └── response/     # Outgoing response shapes
├── entity/           # JPA entities (User, Transaction, Budget)
├── exception/        # Custom exceptions + GlobalExceptionHandler
├── repository/       # Spring Data JPA repositories
├── security/         # JWT utility + auth filter
└── service/
    └── impl/         # Business logic implementations
```

---

## ⚙️ Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose (recommended)

---

### Option 1: Run with Docker Compose (Easiest)

```bash
# Clone the repo
git clone https://github.com/yourusername/finance-tracker.git
cd finance-tracker

# Start the app + PostgreSQL database
docker-compose up --build
```

The API will be available at `http://localhost:8080`

---

### Option 2: Run Locally

**1. Start PostgreSQL**

Make sure you have PostgreSQL running and create a database:
```sql
CREATE DATABASE finance_tracker;
```

**2. Configure `application.properties`**

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/finance_tracker
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
app.jwt.secret=your-secret-key-at-least-256-bits-long
```

**3. Build and run**

```bash
mvn spring-boot:run
```

---

## 📖 API Documentation

Once running, visit Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

---

## 🔐 Authentication Flow

All endpoints (except `/api/auth/**`) require a Bearer token.

**Step 1 — Register**
```http
POST /api/auth/register
Content-Type: application/json

{
  "fullName": "Jane Doe",
  "email": "jane@example.com",
  "password": "securepass123"
}
```

**Step 2 — Login**
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "jane@example.com",
  "password": "securepass123"
}
```

**Step 3 — Use Token**
```http
GET /api/transactions
Authorization: Bearer <your_jwt_token>
```

---

## 📋 API Endpoints

### Auth
| Method | Endpoint              | Description         |
|--------|-----------------------|---------------------|
| POST   | `/api/auth/register`  | Register new user   |
| POST   | `/api/auth/login`     | Login, get token    |

### Transactions
| Method | Endpoint                   | Description                          |
|--------|----------------------------|--------------------------------------|
| POST   | `/api/transactions`        | Create a transaction                 |
| GET    | `/api/transactions`        | Get all (paginated, filterable)      |
| GET    | `/api/transactions/{id}`   | Get transaction by ID                |
| PUT    | `/api/transactions/{id}`   | Update a transaction                 |
| DELETE | `/api/transactions/{id}`   | Delete a transaction                 |

**Query params for GET /api/transactions:**
- `type` — `INCOME` or `EXPENSE`
- `category` — e.g. `FOOD`, `RENT`, `SALARY`
- `page`, `size`, `sort` — pagination

### Budgets
| Method | Endpoint                   | Description                              |
|--------|----------------------------|------------------------------------------|
| POST   | `/api/budgets`             | Create or update a budget                |
| GET    | `/api/budgets?month=&year=`| Get all budgets for a month              |
| GET    | `/api/budgets/summary`     | Monthly summary with budget status       |
| DELETE | `/api/budgets/{id}`        | Delete a budget                          |

---

## 📊 Sample Monthly Summary Response

```json
{
  "month": 4,
  "year": 2026,
  "totalIncome": 3000.00,
  "totalExpenses": 1450.75,
  "netSavings": 1549.25,
  "budgetStatuses": [
    {
      "budgetId": 1,
      "category": "FOOD",
      "monthlyLimit": 400.00,
      "amountSpent": 312.50,
      "remaining": 87.50,
      "overBudget": false,
      "percentageUsed": 78.13
    },
    {
      "budgetId": 2,
      "category": "ENTERTAINMENT",
      "monthlyLimit": 100.00,
      "amountSpent": 138.25,
      "remaining": -38.25,
      "overBudget": true,
      "percentageUsed": 138.25
    }
  ]
}
```

---

## ✅ Running Tests

```bash
# Run all tests
mvn test

# Run only unit tests
mvn test -Dtest=TransactionServiceTest

# Run only integration tests
mvn test -Dtest=AuthControllerIntegrationTest
```

---

## 🗂️ Available Categories

**Expenses:** `FOOD`, `RENT`, `UTILITIES`, `TRANSPORTATION`, `ENTERTAINMENT`, `HEALTHCARE`, `SHOPPING`, `EDUCATION`, `OTHER_EXPENSE`

**Income:** `SALARY`, `FREELANCE`, `INVESTMENT`, `GIFT`, `OTHER_INCOME`

---

## 🌱 Future Improvements

- [ ] Recurring transactions
- [ ] CSV export of transactions
- [ ] Email alerts when over budget
- [ ] Multi-currency support
- [ ] Savings goals tracker

---

## 📄 License

MIT License — free to use for portfolios and learning.
