# ALM Spring Boot backend

This backend uses Spring Data JPA with Oracle JDBC. It exposes REST APIs under `/api` for authentication, assets, liabilities, accounts, scenarios and risk calculations.

## Eclipse

Import this folder using **File > Import > Maven > Existing Maven Projects**, then run `AlmProject2Application` using **Run As > Spring Boot App**.

## Oracle settings

Defaults are in `src/main/resources/application.properties`:

```properties
spring.datasource.url=${ALM_DB_URL:jdbc:oracle:thin:@localhost:1521/FREE}
spring.datasource.username=${ALM_DB_USERNAME:system}
spring.datasource.password=${ALM_DB_PASSWORD:root}
```

For Oracle XE, use `jdbc:oracle:thin:@localhost:1521/XEPDB1`.

## Main endpoints

- `POST /api/auth/signup`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `POST /api/auth/logout`
- `GET /api/assets`
- `GET /api/liabilities`
- `GET /api/accounts`
- `GET /api/scenarios`
- `GET /api/dashboard/summary`
- `GET /api/risk/interest-rate?shock=1.0`
- `GET /api/risk/liquidity`
- `GET /api/risk/credit`
- `GET /api/risk/data-quality`
- `GET /api/risk/scenarios/{scenarioId}`

The development seed users remain usable through their customer email addresses:

- `rahul@example.com` / `password123`
- `priya@example.com` / `password123`

Legacy seed passwords are upgraded to BCrypt after the first successful login.
