# Dev log

## Day 1: Setup
- Generated the Spring Boot 4.2.1 backend (Java 21, Maven) with Web, JPA, PostgreSQL, Flyway, Validation, Actuator and Testcontainers. Added `docker-compose.yml` with PostgreSQL 18, the same major version as Neon's default.
- Broke: the app crashed at startup with `FATAL: invalid value for parameter "TimeZone": "Asia/Calcutta"`. Java on Windows reports IST under its old name `Asia/Calcutta`, the PostgreSQL driver sends it when connecting, and PostgreSQL 18 only accepts `Asia/Kolkata`.
- Fixed: the JVM now runs in UTC (`TimeZone.setDefault` in `main`, and `-Duser.timezone=UTC` for tests). The app stores UTC and converts to IST only for display, so this matches the design.
- `GET /actuator/health` returns `UP`, and the generated context test passes against a Testcontainers PostgreSQL 18.
