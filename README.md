Unicard Ticketing Backend
Lightweight backend for managing public-transport ticketing (Java EE 8 on WildFly 18).
Implements vehicles, ticket issuing/validation, listing, and basic health/metrics/logging.

Tech stack:
OS: Windows
Java 8, Maven
Java EE: JAX-RS, EJB, CDI, JPA, Bean Validation
WildFly 18.0.1.Final
H2 (in-memory; can be swapped for PostgreSQL)
OpenAPI (SmallRye inside the WAR)
Auth: simple API key header (X-API-Key)
Observability: health, metrics, request correlation & latency logs

1) Building & running
Prerequisites
JDK 8
Maven 3.6+
WildFly 18.0.1.Final unpacked locally (e.g., C:\wildfly-18.0.1.Final)

1.1 Build
mvn clean package -DskipTests
Produces target/unicard-backend.war

1.2 Start WildFly
C:\wildfly-18.0.1.Final\bin\standalone.bat -c standalone-full.xml

1.3 Configure H2 datasource
C:\wildfly-18.0.1.Final\bin\jboss-cli.bat --connect

/subsystem=datasources/jdbc-driver=h2:add(driver-name=h2,driver-module-name=com.h2database.h2,driver-xa-datasource-class-name=org.h2.jdbcx.JdbcDataSource)
/subsystem=datasources/data-source=UnicardDS:add(jndi-name=java:/jdbc/UnicardDS, driver-name=h2, connection-url=jdbc:h2:mem:unicard;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE, user-name=sa, password=sa, check-valid-connection-sql="SELECT 1", enabled=true)
/subsystem=datasources/data-source=UnicardDS:test-connection-in-pool
:reload

1.4 Deploy the WAR
From CLI:
deploy target/unicard-backend.war --force

1.5 API key
Requests (except /api/health, /api/metrics, /api/openapi, /api/openapi-ui, /api/info) expect:
command: X-API-Key: dev-key



2) Using the API
Base URL: http://localhost:8080/unicard-backend/api
