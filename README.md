# 💰 Expense Tracker - Personal Finance Management

A production-quality, full-stack application for tracking personal expenses with a robust backend API and intuitive frontend UI.

## 🎯 Overview

This Expense Tracker helps users record, view, filter, and analyze their personal expenses in real-time. Built with **Java Spring Boot** and modern **vanilla JavaScript**, it handles real-world scenarios like unreliable networks, browser refreshes, and concurrent updates gracefully.

## ✨ Features Implemented

### Core Features (Acceptance Criteria)
- ✅ **Create Expenses** - Add expenses with amount, category, description, and date
- ✅ **View Expenses** - Display all expenses in a clean, organized list
- ✅ **Filter by Category** - Quickly find expenses for specific categories
- ✅ **Sort by Date** - Expenses are automatically sorted by newest first
- ✅ **Total Calculation** - See the total amount of visible expenses after filtering
- ✅ **Idempotent Creation** - Handles retries without creating duplicates (even with page refreshes)

### Additional Production Features
- ✅ **Input Validation** - Client-side validation + server-side validation
- ✅ **Error Handling** - Graceful error messages for network failures and invalid inputs
- ✅ **Loading States** - Visual feedback during API calls
- ✅ **Offline Detection** - Alerts user when offline, reconnects automatically
- ✅ **Delete Functionality** - Remove expenses with confirmation
- ✅ **Auto-Sync** - Auto-reloads expenses when tab becomes active
- ✅ **Responsive Design** - Works on desktop, tablet, and mobile devices
- ✅ **Secure Handling** - XSS prevention with input sanitization
- ✅ **BigDecimal for Money** - Proper decimal handling to avoid floating-point errors

## 🏗️ Architecture & Design Decisions

### Backend (Spring Boot)

**Technology Stack:**
- Java 21 (LTS version)
- Spring Boot 3.2.0
- Spring Data JPA (ORM)
- H2 Database (file-persistent in-memory)
- Lombok (reduce boilerplate)

**Key Design Patterns:**

1. **Idempotency for Retry Handling**
   - Every expense creation includes an `idempotencyKey`
   - The backend stores this key linked to the expense ID
   - Retried requests with the same key return the same response without creating duplicates
   - **Why?** Handles network timeouts, page refreshes, and browser crashes gracefully
   - Tables: `idempotency_keys` table with unique constraint

2. **Layered Architecture**
   ```
   Controller (REST endpoints)
        ↓
   Service (Business logic, idempotency handling)
        ↓
   Repository (JPA data access)
        ↓
   Entity (JPA-mapped database tables)
   ```

3. **Money Handling**
   - Uses `java.math.BigDecimal` for all monetary values
   - Prevents floating-point precision errors
   - Configured in H2 as `DECIMAL(19, 2)` for ₹ support

4. **Data Model**
   ```
   Expense:
   - id (Long, PK)
   - amount (BigDecimal, precision: 19, scale: 2)
   - category (String)
   - description (String, max 500 chars)
   - date (LocalDate)
   - createdAt (LocalDateTime, immutable)
   
   IdempotencyKey:
   - id (Long, PK)
   - idempotencyKey (String, unique, indexed)
   - expenseId (Long, FK)
   - createdAt (LocalDateTime)
   ```

5. **Error Handling**
   - Global exception handler for consistent error responses
   - Field-level validation errors with detailed messages
   - HTTP status codes (201 Created, 200 OK, 400 Bad Request, 404 Not Found, 500 Server Error)

**API Endpoints:**
```
POST   /api/expenses                    Create new expense (idempotent)
GET    /api/expenses                    List all expenses
GET    /api/expenses?category=Food      Filter by category
GET    /api/expenses/{id}               Get single expense
DELETE /api/expenses/{id}               Delete expense
GET    /api/expenses/calculate/total    Get total amount
```

### Frontend (Vanilla JavaScript)

**Technology Stack:**
- Vanilla JavaScript (no frameworks - lightweight & flexible)
- HTML5 semantic markup
- CSS3 with CSS Grid & Flexbox
- Fetch API for HTTP requests

**Key Features:**

1. **Idempotency Key Generation**
   - Client generates unique key: `${timestamp}-${random}`
   - Sent with each POST request
   - Server uses this to prevent duplicates

2. **Form Handling**
   - Client-side validation before submission
   - Error messages shown per field
   - Prevents negative amounts, requires date
   - Date validation: can't be in the future

3. **Real-time Updates**
   - Auto-refresh every 30 seconds
   - Reload when tab becomes active (detects concurrent updates)
   - Manual filter/sort with instant feedback

4. **Offline Support**
   - Detects online/offline status
   - Disables forms when offline
   - Auto-syncs when connection restored

5. **Error Resilience**
   - 10-second request timeout with user-friendly messages
   - Distinguishes between network errors and validation errors
   - Keeps form data on failure for user to retry

## 📊 Database

**Persistence:** H2 Database (file-based at `./data/expensedb`)

**Why H2?**
- ✅ No external database setup needed
- ✅ File persistence (survives app restarts)
- ✅ SQL standard support
- ✅ Perfect for small-to-medium apps
- ✅ Easy to migrate to PostgreSQL/MySQL later

**Tables:**
```sql
CREATE TABLE expenses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    amount DECIMAL(19, 2) NOT NULL,
    category VARCHAR(255) NOT NULL,
    description VARCHAR(500) NOT NULL,
    date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE idempotency_keys (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    expense_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    INDEX idx_idempotency_key (idempotency_key)
);
```

## 🚀 Getting Started

### Prerequisites
- Java 21 (LTS)
- Maven 3.9+

### Installation & Run

1. **Clone/Download the project**
   ```bash
   cd expense-tracker
   ```

2. **Build the project**
   ```bash
   mvn clean package
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - **Frontend:** Open `http://localhost:8080` in your browser
   - **Backend API:** `http://localhost:8080/api/expenses`
   - **H2 Console:** `http://localhost:8080/h2-console` (for debugging)

### Default H2 Credentials
- **URL:** `jdbc:h2:file:./data/expensedb`
- **Username:** `sa`
- **Password:** (empty)

## 📝 Usage Examples

### Create an Expense
```bash
curl -X POST http://localhost:8080/api/expenses \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 500.50,
    "category": "Food",
    "description": "Lunch at restaurant",
    "date": "2026-02-19",
    "idempotencyKey": "unique-key-123"
  }'
```

### Get All Expenses
```bash
curl http://localhost:8080/api/expenses
```

### Filter by Category
```bash
curl "http://localhost:8080/api/expenses?category=Food"
```

### Delete an Expense
```bash
curl -X DELETE http://localhost:8080/api/expenses/1
```

## 🔧 Trade-offs & Design Decisions

### 1. **No Framework for Frontend**
- **Decision:** Vanilla JavaScript instead of React/Vue
- **Benefits:** No build process, smaller bundle, easy to understand
- **Trade-off:** Less abstraction, but complexity is manageable for this scope

### 2. **In-Memory Database with File Persistence**
- **Decision:** H2 instead of PostgreSQL/MySQL
- **Benefits:** Zero infrastructure, easy setup, suitable for personal use
- **Trade-off:** Not ideal for high-concurrency scenarios; would upgrade to PostgreSQL for production at scale

### 3. **Idempotency via Database Table**
- **Decision:** Store idempotency keys in `idempotency_keys` table
- **Benefits:** Simple, reliable, database-backed
- **Trade-off:** Additional database lookup; could use Redis for high-throughput APIs

### 4. **Client-Side Idempotency Key Generation**
- **Decision:** Client generates and sends the key
- **Benefits:** Simple, no need for separate UUID service
- **Trade-off:** Assumes clock synchronization; accepts minor key collision risk (negligible)

### 5. **No Authentication/Authorization**
- **Decision:** Skipped for MVP
- **Reasoning:** Timeboxed feature set; would add JWT/OAuth for multi-user app
- **Impact:** All expenses visible to all users (single-user app assumption)

### 6. **No Real-time WebSockets**
- **Decision:** Polling + manual refresh instead of WebSockets
- **Benefits:** Simpler backend, works behind proxies
- **Trade-off:** ~30-second delay for concurrent updates; acceptable for personal finance app

## 🧪 Testing Scenarios Covered

### Real-World Conditions

1. **Network Retry (Idempotency)**
   - Submit form → Network timeout → Retry same request
   - Expected: Returns same expense, no duplicate created
   - Verified: Idempotency key prevents duplicates

2. **Browser Refresh After Submit**
   - Click Submit → Page refreshes before response arrives
   - Expected: Page reloads, expense still created
   - Verified: Idempotency key persists across refreshes

3. **Form Input Validation**
   - Try negative amount → Shows error
   - Try future date → Shows error
   - Try empty category → Shows error
   - Expected: Form validates before sending

4. **Network Failure Handling**
   - Disconnect network → Try to add expense
   - Expected: Shows timeout error, keeps form data for retry
   - Verified: 10-second timeout with clear message

5. **Offline Mode**
   - Go offline → Returns error + "You are offline" message
   - Come back online → Auto-syncs
   - Expected: Data consistency

6. **Concurrent Updates**
   - Open app in 2 tabs → Add expense in tab 1
   - Expected: Tab 2 auto-syncs and shows new expense
   - Verified: 30-second auto-refresh + visibility change handler

7. **Category Filtering**
   - Add multiple expenses → Filter by category
   - Expected: Only selected category shown, total recalculated
   - Verified: Works with empty states

8. **Delete with Confirmation**
   - Click delete → Cancel dialog → Expense unchanged
   - Click delete → Confirm → Expense removed
   - Expected: Safe deletion with confirmation

## 📦 Project Structure

```
expense-tracker/
├── pom.xml                          Maven configuration
├── README.md                        This file
│
├── src/main/java/com/expensetracker/
│   ├── ExpenseTrackerApplication.java
│   ├── controller/
│   │   └── ExpenseController.java   REST endpoints
│   ├── service/
│   │   └── ExpenseService.java      Business logic + idempotency
│   ├── repository/
│   │   ├── ExpenseRepository.java
│   │   └── IdempotencyKeyRepository.java
│   ├── entity/
│   │   ├── Expense.java
│   │   └── IdempotencyKey.java
│   ├── dto/
│   │   ├── ExpenseRequest.java
│   │   └── ExpenseResponse.java
│   └── exception/
│       ├── ResourceNotFoundException.java
│       └── GlobalExceptionHandler.java
│
├── src/main/resources/
│   ├── application.properties        Spring Boot config
│   └── static/
│       ├── index.html               Main UI
│       ├── styles.css               Styling
│       └── script.js                Frontend logic
│
└── data/
    └── expensedb.h2.db              Database file (auto-created)
```

## 🎓 Learning & Implementation Notes

### Key Technologies Used
1. **Spring Boot** - Rest API with validation and exception handling
2. **Spring Data JPA** - ORM for database interactions
3. **BigDecimal** - Correct money handling
4. **H2 Database** - Persistent data store
5. **Fetch API** - Browser HTTP client
6. **CSS Grid/Flexbox** - Responsive layouts
7. **JavaScript async/await** - Clean async code

### Production-Ready Features
- ✅ Input validation (client + server)
- ✅ Error handling with meaningful messages
- ✅ Idempotency for reliability
- ✅ Proper HTTP status codes
- ✅ Responsive design (mobile, tablet, desktop)
- ✅ XSS prevention (input sanitization)
- ✅ Loading states and timeouts
- ✅ Graceful offline handling

## 🚢 Deployment

### Deploy to Cloud

**Option 1: Azure App Service**
```bash
# Create JAR
mvn clean package

# Upload to Azure
az webapp deployment source config-zip --name <app-name> \
  --resource-group <group> --src target/expense-tracker-1.0.0.jar
```

**Option 2: Docker**
```dockerfile
FROM openjdk:21-jdk-slim
COPY target/expense-tracker-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Option 3: Traditional Server**
```bash
java -jar target/expense-tracker-1.0.0.jar
```

## 📈 Future Enhancements

- [ ] User authentication (JWT)
- [ ] Multiple user support with data isolation
- [ ] Category summary view (pie chart, bar graph)
- [ ] Export to CSV/PDF
- [ ] Budget tracking and alerts
- [ ] Recurring expenses
- [ ] Receipt image upload
- [ ] Real-time WebSocket updates
- [ ] Mobile app (React Native)
- [ ] Expense sharing & splitting

## 📄 License

This project is provided as-is for educational and personal use.

## 🙋 Support

For issues or questions, refer to the code comments and server logs at:
- `target/logs/` (if configured)
- H2 Console: `http://localhost:8080/h2-console`

---

**Built with ❤️ for financial clarity and code excellence.**
