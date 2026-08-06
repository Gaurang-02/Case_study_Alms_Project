# Asset Liability Management System (ALMS)

## Overview
The **Asset Liability Management System (ALMS)** is a small enterprise‑grade application that allows authorized bank employees to manage and analyse:
* Bank assets and liabilities
* Interest‑rate, liquidity and credit risk
* Data‑quality and maturity‑gap reporting
* Scenario analysis and net‑interest‑income calculations

The system is split into two independent modules:

* **ALMS_Frontend** – a web UI built with **Oracle JET** (JavaScript, RequireJS/AMD, Knockout). It provides the screens for CRUD operations on assets, liabilities and scenarios and visualises the data returned by the backend.
* **ALMS_Backend** – a **Spring Boot 3** REST API (Java 17) that implements the business logic, persistence with **Spring Data JPA**, and connects to an **Oracle Database**. All financial calculations are performed here; the UI never duplicates core logic.

Both modules are packaged in a single repository for convenience but can be built and run independently.

---

## Architecture

```
Oracle JET Frontend (ALMS_Frontend)
    ⇅ REST API (JSON over HTTP, CORS enabled)
Spring Boot Backend (ALMS_Backend)
    ⇅ Oracle Database (JDBC, JPA)
```

* **Frontend** communicates with the backend via the base URL `http://localhost:8080/api` (see `src/js/services/apiService.js`).
* **Backend** exposes the endpoints documented in `ALMS_Backend/README-INTEGRATION.md` – authentication, assets, liabilities, accounts, scenarios and risk calculations.
* All security‑sensitive operations require an authenticated HTTP session (`HttpSession` cookie) which the UI forwards automatically (`credentials: 'include'`).

---

## Tech Stack

### Frontend (`ALMS_Frontend`)
* **Oracle JET 20** – component library, routing (`CoreRouter`) and charting.
* **RequireJS/AMD** – module loading.
* **Knockout** – view‑model binding.
* **Node.js ≥ 16** – build tooling (`npm`, `ojet` CLI).
* **Webpack**, **SASS**, **Jest** – development / testing utilities.

### Backend (`ALMS_Backend`)
* **Java 17**
* **Spring Boot 3** (Web MVC, Actuator, Data JPA, Security Crypto)
* **Oracle JDBC (ojdbc11)**
* **Maven Wrapper** – `./mvnw` / `mvnw.cmd` for reproducible builds.
* **MapStruct, Jakarta Validation, Swagger/OpenAPI** – (present in the project skeleton, ready for use).
* **JUnit 5, Mockito** – unit‑testing framework.

### Database
* **Oracle Database** – Free or XE edition. Default connection details are defined in `ALMS_Backend/src/main/resources/application.properties` and can be overridden with environment variables:
  * `ALM_DB_URL`
  * `ALM_DB_USERNAME`
  * `ALM_DB_PASSWORD`

---

## Prerequisites

* **Node.js** (v16+). Recommended to use the latest LTS.
* **Java Development Kit** (JDK 17).
* **Maven** (the Maven wrapper is included, you can also use a locally installed Maven).
* **Oracle Database** (Free or XE) listening on the default port `1521`.
* **Git** – to clone the repository if you haven’t already.

---

## Getting Started

### 1. Backend – Spring Boot API
```bash
# Clone the repo (if you haven't already)
git clone https://github.com/your-repo/ALM-FINAL-Project.git
cd ALM-FINAL-Project/ALMS_Backend

# Build and run using the Maven wrapper (Linux/macOS)
./mvnw spring-boot:run

# Windows alternative
mvnw.cmd spring-boot:run
```
The application starts on **port 8080**. Verify it is up with:
```bash
curl http://localhost:8080/actuator/health
```
The backend creates the required tables on first start (`spring.jpa.hibernate.ddl-auto=create`).

#### Configuration
Edit `src/main/resources/application.properties` for custom DB settings or set the environment variables listed above.

### 2. Frontend – Oracle JET UI
```bash
cd ../ALMS_Frontend
npm install          # installs JET and dev dependencies
npm start            # runs `ojet serve` – UI available at http://localhost:8000
```
The development server proxies API calls to `http://localhost:8080/api`.

#### Production Build
```bash
npm run build        # creates an optimized bundle in the `web` folder
```
You can serve the generated `web` directory with any static HTTP server.

---

## Integration Details

* **API Base URL** – `http://localhost:8080/api` (configured in `ALMS_Frontend/src/js/services/apiService.js`).
* **Authentication** – Username/password login via `/api/auth/login`. Successful login creates a server‑side session cookie that the UI automatically includes in subsequent requests.
* **Seed Users** – See `ALMS_Backend/EMPLOYEE-CRUD-README.md` for default credentials (admin, analyst, risk). Additional demo users are listed in `ALMS_Backend/README-INTEGRATION.md`.
* **CORS** – Development configuration allows the JET dev server to call the backend. For production deployments configure the backend's CORS settings accordingly.

---

## Useful Documentation

* `ALMS_Frontend/README-INTEGRATION.md` – steps to run the JET UI, npm scripts, and front‑end specific notes.
* `ALMS_Backend/README-INTEGRATION.md` – backend launch instructions, database seed details, and endpoint list.
* `.clinerules` in both modules – coding standards, package structure rules and banking data‑type conventions.

---

## License & Contributions
This project is **private** (the `package.json` flag `private: true`). If you are a contributor, follow the coding standards defined in each module’s `.clinerules` file. Open a pull request with a clear description of changes.

---

## Contact
For questions or issues, reach out to the repository maintainers or open an issue on the GitHub project page.
