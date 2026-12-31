# Dev log

## Day 1: Setup
- Generated the Spring Boot 4.2.1 backend (Java 21, Maven) with Web, JPA, PostgreSQL, Flyway, Validation, Actuator and Testcontainers. Added `docker-compose.yml` with PostgreSQL 18, the same major version as Neon's default.
- Broke: the app crashed at startup with `FATAL: invalid value for parameter "TimeZone": "Asia/Calcutta"`. Java on Windows reports IST under its old name `Asia/Calcutta`, the PostgreSQL driver sends it when connecting, and PostgreSQL 18 only accepts `Asia/Kolkata`.
- Fixed: the JVM now runs in UTC (`TimeZone.setDefault` in `main`, and `-Duser.timezone=UTC` for tests). The app stores UTC and converts to IST only for display, so this matches the design.
- `GET /actuator/health` returns `UP`, and the generated context test passes against a Testcontainers PostgreSQL 18.

## Day 2: Schema and entities
- Wrote `V1__init_schema.sql` (9 tables) and an entity, plus a repository, for each table, grouped by feature: `user`, `catalog`, `show`, `booking`.
- Every `@ManyToOne` is LAZY, enums are stored as strings, IDs use IDENTITY, timestamps are `Instant`, and `created_at` is set by `@CreationTimestamp`, because an entity that sends NULL skips the database default and fails the insert.
- Hibernate's `validate` passed on the first run. It only compares tables, columns and types, so `EntityMappingTests` also inserts one row into every table and reads it back. That covers NOT NULL, the CHECK constraints and the enum names.
- Entities have a protected no-argument constructor for JPA, a public constructor for the required fields, and getters. Setters come later, when a feature actually changes a field.
