# Unicard Ticketing Backend

Lightweight backend for managing ticketing in public transport. Built with **Java EE 8** on **WildFly 18**, it supports vehicle registration, ticket issuing/validation, listings, and basic health/metrics/logging.

---

## Tech Stack

- **Java 8**, **Maven**
- **Java EE**: JAX-RS, EJB, CDI, JPA, Bean Validation
- **WildFly 18.0.1.Final**
- **H2** (in-memory; can be swapped for PostgreSQL)
- **OpenAPI** via SmallRye (bundled inside the WAR)
- **Auth**: simple API key header (`X-API-Key`)
- **Observability**: health, metrics, request correlation ID & latency logs

---

## 1) Building & Running

### Prerequisites
- JDK 8
- Maven 3.6+
- Unpacked **WildFly 18.0.1.Final** (e.g., `C:\wildfly-18.0.1.Final`)

### 1.1 Build
```bash
mvn clean package -DskipTests
```
Produces `target/unicard-backend.war`.

### 1.2 Start WildFly
```bash
C:\wildfly-18.0.1.Final\bin\standalone.bat -c standalone-full.xml

```

### 1.3 Configure the H2 DataSource (one-time)
Open the CLI:
```bash

C:\wildfly-18.0.1.Final\bin\jboss-cli.bat --connect

```
Then run:
```cli
/subsystem=datasources/jdbc-driver=h2:add(driver-name=h2,driver-module-name=com.h2database.h2,driver-xa-datasource-class-name=org.h2.jdbcx.JdbcDataSource)
/subsystem=datasources/data-source=UnicardDS:add(jndi-name=java:/jdbc/UnicardDS, driver-name=h2, connection-url=jdbc:h2:mem:unicard;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE, user-name=sa, password=sa, check-valid-connection-sql="SELECT 1", enabled=true)
/subsystem=datasources/data-source=UnicardDS:test-connection-in-pool
:reload
```

### 1.4 Deploy the WAR
From the CLI:
```cli
deploy target/unicard-backend.war --force
```

### 1.5 API Key
All routes except `/api/health`, `/api/metrics`, `/api/openapi`, `/api/openapi-ui`, `/api/info` require:
```
X-API-Key: dev-key
```
Override via system property or environment variable:
- Start WildFly with `-Dapi.key=<your-key>`; or
- Set `API_KEY=<your-key>` in the environment.

---

## 2) Using the API

**Base URL:** `http://localhost:8080/unicard-backend/api`

### Vehicles
- **Create** — `POST /vehicles`
  ```json
  { "registrationNumber": "B1234AB", "type": "BUS", "capacity": 50 }
  ```
  - **201 Created** (returns the resource + `Location`)
  - **409 Conflict** if registration number already exists

- **Get by id** — `GET /vehicles/{id}`
  - **200 OK** with the resource
  - **404 Not Found** if it doesn’t exist

- **List tickets for a vehicle** —  
  `GET /vehicles/{id}/tickets?validated=true|false&page=0&size=20`  
  - **200 OK** with an array of tickets  
  - **404 Not Found** if the vehicle doesn’t exist

### Tickets
- **Issue** — `POST /tickets`
  ```json
  { "vehicleId": 1, "passengerName": "Ivan Ivanov" }
  ```
  - **201 Created** (returns a ticket with unique `code`)
  - **404 Not Found** if vehicle does not exist
  - **409 Conflict** if capacity is full (no seats available)

- **Validate** — `POST /tickets/{code}/validate`
  - **200 OK** (returns ticket with `validated=true` and `validatedAt`)
  - **404 Not Found** if the code does not exist
  - **409 Conflict** if already validated (or concurrent validation detected)

---

## 3) OpenAPI

- **Definition (YAML):**  
  `http://localhost:8080/unicard-backend/api/openapi`

> The OpenAPI document is generated at build time (SmallRye Maven plugin) and served by the app.

---

## 4) Monitoring & Observability

- **Health** — `GET /health`  
  Response:
  ```json
  { "status": "UP" }
  ```
  Performs a simple DB check (`SELECT 1`).

- **Metrics** — `GET /metrics`  
  Response (example):
  ```json
  {
    "vehicles": 3,
    "tickets": 42,
    "validatedTickets": 17,
  }
  ```

- **Info** — `GET /info`  
  Returns artifact name, version (from MANIFEST), build time, start time and uptime.

- **Logs & Correlation**
  - Each response includes headers:
    - `X-Request-ID` (incoming or generated UUID)
    - `X-Response-Time-ms` (server processing time)
    ```
    cid=... remote=127.0.0.1 GET http://localhost:8080/unicard-backend/api/vehicles 201 12ms
    ```

> `health`, `metrics`, `openapi`, `openapi-ui`, `info` are publicly accessible (no API key needed).


---

## 6) Postman

Ready-made files for import:
Folder in project: Postman
- **Collection:** `Unicard-Backend.postman_collection.json`  
- **Environment:** `Unicard-Backend-Local.postman_environment.json`



