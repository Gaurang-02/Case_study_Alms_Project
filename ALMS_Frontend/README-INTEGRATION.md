# ALM frontend and backend integration

## Architecture

- Frontend: Oracle JET 20, RequireJS/AMD, Knockout and CoreRouter.
- Backend: Spring Boot, Spring Data JPA, Oracle JDBC and Oracle Database.
- API base: `http://localhost:8080/api` (configured in `src/js/services/apiService.js`).
- Authentication: server-side `HttpSession` cookie. The frontend sends requests with `credentials: 'include'`.

## Run the Oracle JET frontend in VS Code

1. Install Node.js 18 or newer.
2. Open the frontend folder in VS Code.
3. Open **Terminal > New Terminal**.
4. Run:

```bash
npm install
npm start
```

The OJET development server normally opens at `http://localhost:8000`.

Production build:

```bash
npm run build
```

## Run the Spring Boot backend in Eclipse

1. Start Oracle Database Free/XE and confirm the listener is running on port `1521`.
2. In Eclipse choose **File > Import > Maven > Existing Maven Projects**.
3. Select the backend folder containing `pom.xml`.
4. Wait for Maven dependencies to finish downloading.
5. Open `src/main/resources/application.properties` and verify the Oracle service name and credentials.
6. Right-click the project and choose **Run As > Spring Boot App**.
7. Verify `http://localhost:8080/actuator/health` and `http://localhost:8080/api/assets`.

Default development database settings:

```properties
spring.datasource.url=jdbc:oracle:thin:@localhost:1521/FREE
spring.datasource.username=system
spring.datasource.password=root
```

For Oracle XE, the URL may instead be:

```properties
spring.datasource.url=jdbc:oracle:thin:@localhost:1521/XEPDB1
```

Prefer environment variables instead of committing credentials:

```text
ALM_DB_URL
ALM_DB_USERNAME
ALM_DB_PASSWORD
ALM_FRONTEND_ORIGINS
```

## SQL Developer

Create a connection using the same values as `application.properties`:

- Username: `SYSTEM`
- Password: `root`
- Hostname: `localhost`
- Port: `1521`
- Service name: `FREE` (or `XEPDB1` for XE)

After connecting, expand:

`Connections > SYSTEM > Tables`

Use **Refresh** if tables are not immediately visible. The application creates these tables on startup: `APP_USER`, `CUSTOMER`, `ACCOUNT`, `INTEREST_RATE`, `ASSET`, `LIABILITY`, and `SCENARIO`.

Useful query:

```sql
SELECT table_name
FROM user_tables
ORDER BY table_name;
```

Because `spring.jpa.hibernate.ddl-auto=create` is configured for development, the tables are dropped and recreated whenever the backend restarts. Change this to `update` if you need data to survive restarts during development.
