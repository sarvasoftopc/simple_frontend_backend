# Getting Started

### Reference Documentation

For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/3.5.6/maven-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/3.5.6/maven-plugin/build-image.html)
* [Spring Boot DevTools](https://docs.spring.io/spring-boot/3.5.6/reference/using/devtools.html)
* [Thymeleaf](https://docs.spring.io/spring-boot/3.5.6/reference/web/servlet.html#web.servlet.spring-mvc.template-engines)
* [Spring Reactive Web](https://docs.spring.io/spring-boot/3.5.6/reference/web/reactive.html)

### Guides

The following guides illustrate how to use some features concretely:

* [Handling Form Submission](https://spring.io/guides/gs/handling-form-submission/)
* [Building a Reactive RESTful Web Service](https://spring.io/guides/gs/reactive-rest-service/)

### Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the
parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.



## Project notes (Tooling and How to run)

- IDE: Developed and tested with IntelliJ IDEA Ultimate. Use the built-in Database tool to connect to Postgres using the same JDBC URL shown below.
- Git: Use IntelliJ’s built-in Git client to commit and push.
- HTTP testing: Use IntelliJ’s built-in HTTP client. See src/test/http/products.http for ready-made requests (supports Basic auth).
- JVM: Source/target is Java 21, which runs on latest JVMs. You can run on a newer JDK while keeping source/target at 21 for maximum compatibility.

### Configuration
Environment variables (with defaults) for local dev:
- PORT (default: 8080)
- BASIC_USER (default: admin)
- BASIC_PASSWORD (default: admin)
- DB_HOST (default: localhost)
- DB_PORT (default: 5432)
- DB_NAME (default: demo)
- DB_USER (default: postgres)
- DB_PASSWORD (default: postgres)
- JDBC_URL (optional; overrides host/port/name if set) (default: jdbc:postgresql://localhost:5432/demo)

Spring properties are in src/main/resources/application.properties. A Docker-specific profile is available at src/main/resources/application-docker.properties (activated with SPRING_PROFILES_ACTIVE=docker).

Quick start (local Postgres on your machine):
1) cp .env.example .env and adjust if needed (ensure DB_* match your local Postgres). The provided .env defaults (postgres/postgres) match docker-compose.yml.
2) Start your local Postgres (or use Docker DB only: docker compose up -d db).
3) Run the app from IntelliJ (Run configuration) or with Maven: mvn spring-boot:run

Quick start (everything in Docker):
1) cp .env.example .env (you can keep defaults).
2) docker compose -f docker-compose.app.yml up --build
3) Open http://localhost:8080

Troubleshooting auth failures (FATAL: password authentication failed):
- Ensure the app and database use the same credentials. Either:
  - Use the defaults everywhere: DB_USER=postgres, DB_PASSWORD=postgres (matches docker-compose.yml), or
  - Set DB_USER/DB_PASSWORD (or JDBC_URL) in your .env to match your local Postgres user, and restart the app.
- If you previously created the Postgres container with different creds, remove it so compose can recreate with new creds: docker compose down -v && docker compose up -d db

Notes:
- If the app runs inside Docker, DB_HOST=db is set automatically and the 'docker' Spring profile points to that host.
- Flyway runs automatically on startup using the same datasource and includes connection retries for slow starts.

### Security
- HTTP Basic auth is enabled.
- GET / and GET /products are public, while modifying endpoints (POST /products and POST /sync) require Basic auth.
- Change BASIC_USER/BASIC_PASSWORD in your environment for production.

### Database
- Flyway migration V1__init.sql creates the products table with a JSONB column for variants.
- The app uses HikariCP, configured to not fail application startup if the database is not immediately available (initialization-fail-timeout=0).

### Data sync
- Scheduled job fetches up to 50 products from https://famme.no/products.json at startup and every 6 hours.
- You can also trigger sync manually with POST /sync (requires Basic auth).

### Frontend
- Thymeleaf templates with HTMX and Font Awesome.
- Button to load products from DB, and a form to add a product without page reload.



## Running with Docker Desktop Postgres (pgAdmin) using admin/password
If you already have Postgres running in Docker Desktop and you connect to it from pgAdmin with username "admin" and password "password", do this:

1) Copy env file and set DB credentials to match your Postgres
   - cp .env.example .env
   - Edit .env and ensure:
     - DB_HOST=localhost (or the host/port you use in pgAdmin)
     - DB_PORT=5432 (change if your container maps a different port)
     - DB_NAME=demo (or the database name you use)
     - DB_USER=admin
     - DB_PASSWORD=password
   - Optional: Instead of the split variables above, you can set a single JDBC_URL, e.g.
     - JDBC_URL=jdbc:postgresql://localhost:5432/demo

2) Start the app
   - From IntelliJ: Run the SimpleFrontendBackendApplication configuration
   - Or via Maven: mvn spring-boot:run

3) Open the web app
   - http://localhost:8080

4) Auth for modifying actions
   - Viewing is public (GET /, GET /products)
   - Adding or syncing requires HTTP Basic auth; defaults are BASIC_USER=admin, BASIC_PASSWORD=admin (configurable in .env)

Troubleshooting
- If you still see FATAL: password authentication failed, double-check DB_USER/DB_PASSWORD in .env match the user you log into with pgAdmin.
- If your Postgres listens on a different host/port, update DB_HOST/DB_PORT or use JDBC_URL.
- The app loads .env automatically on startup, so you don’t need to export shell vars.
