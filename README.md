# Hero Cycles – Bicycle Configuration and Pricing Management System

A full-stack enterprise web application for **Hero Cycles** to centralize bicycle component catalogs, maintain immutable component price histories, enforce compatibility rules, calculate prices on the backend, and save point-in-time bicycle configuration quotes.

---

## Technology Stack

- **Frontend:** HTML5, CSS3, Vanilla JavaScript, Tailwind CSS
- **Backend:** Java 17, Spring Boot 3.3.5 (Spring Web, Spring Data JPA, Hibernate, Spring Validation, Spring Security + JWT)
- **Database:** MySQL 8.x (with H2 MySQL-mode for automated integration tests)
- **Communication:** REST APIs (JSON)

---

## Project Folder Structure

```text
hero-cycles-configurator/
├── README.md
├── docs/
│   └── API_DOCUMENTATION.md
├── database/
│   ├── 01_schema.sql
│   └── 02_seed_data.sql
├── frontend/
│   ├── index.html
│   ├── login.html
│   ├── admin-dashboard.html
│   ├── components.html
│   ├── component-form.html
│   ├── price-history.html
│   ├── sales-dashboard.html
│   ├── configure-bicycle.html
│   ├── configurations.html
│   ├── configuration-details.html
│   ├── css/styles.css
│   └── js/
│       ├── config.js
│       ├── api.js
│       ├── auth.js
│       ├── ui.js
│       ├── layout.js
│       └── pages/
└── backend/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/herocycles/
        │   │   ├── HeroCyclesApplication.java
        │   │   ├── config/
        │   │   ├── controller/
        │   │   ├── dto/
        │   │   ├── entity/
        │   │   ├── exception/
        │   │   ├── repository/
        │   │   └── service/
        │   │       └── impl/
        │   └── resources/
        │       ├── application.yml
        │       └── static/            # Synced frontend assets served on :8080
        └── test/
            ├── java/com/herocycles/HeroCyclesIntegrationTest.java
            └── resources/application-test.yml
```

---

## Local Setup & Running Instructions

### Prerequisites
- **Java 17** or higher (`java -version`)
- **Apache Maven 3.9+** (`mvn -version`)
- **MySQL 8.0+** (`mysql --version`)

### Step 1: Initialize MySQL Database
Run the schema and seed scripts in MySQL:

```bash
mysql -u root -p < database/01_schema.sql
mysql -u root -p < database/02_seed_data.sql
```

### Step 2: Configure Environment Variables (Optional)
`backend/src/main/resources/application.yml` reads externalized configuration with sensible local defaults:

| Variable | Default | Description |
| :--- | :--- | :--- |
| `DB_URL` | `jdbc:mysql://localhost:3306/hero_cycles_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata` | MySQL JDBC URL |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | `root` | MySQL password |
| `JWT_SECRET` | *(dev fallback)* | 256-bit+ HMAC secret key |
| `SERVER_PORT` | `8080` | Spring Boot HTTP port |

### Step 3: Run the Backend & Frontend
Spring Boot serves both the REST APIs and the static frontend from `http://localhost:8080`:

```bash
cd backend
mvn spring-boot:run
```

Open your browser at: **http://localhost:8080/login.html**

*(Optional)* If you serve `frontend/` separately on port `5500` (e.g., VS Code Live Server), `frontend/js/config.js` automatically targets `http://localhost:8080/api`.

---

## Demo User Accounts

| Role | Username | Password | Capabilities |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `Admin@123` | Add/edit components, activate/deactivate, update prices, view price history, view all configurations |
| **SALESPERSON** | `sales1` | `Sales@123` | Browse active components, configure bicycles, view live backend pricing, save & view configurations |
| **SALESPERSON** | `sales2` | `Sales@123` | Secondary salesperson account for verifying per-user configuration isolation |

---

## Running Automated Tests

The test suite (`HeroCyclesIntegrationTest`) runs against an isolated in-memory H2 database in MySQL mode and verifies authentication, RBAC (`403` for salesperson price edits), component CRUD, price history audit transitions, the ₹4,680 example pricing calculation, compatibility validation, and historical configuration price snapshots:

```bash
cd backend
mvn test
```

---

## Key Business & Security Guarantees

1. **No Frontend Price Trust:** `POST /api/configurations` ignores any client price values and independently resolves active components, validates compatibility (`DISC_ONLY` / `RIM_ONLY` frames vs `DISC` / `RIM` brakes), and calculates `BigDecimal` totals inside a `@Transactional` boundary.
2. **Immutable Price History:** Updating a component price acquires a pessimistic row lock, sets `effective_to` on the previous active `price_history` entry, and inserts a new active entry.
3. **Immutable Configuration Snapshots:** `configuration_items` stores `unit_price`, `component_name_snapshot`, and `price_history_id` at creation time so subsequent price changes never affect historical quotes.
4. **Strict RBAC:** Spring Security filter chain + `@PreAuthorize("hasRole('ADMIN')")` prevent unauthorized component or price mutations.
