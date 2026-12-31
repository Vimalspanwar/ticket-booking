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

## Day 3: Admin APIs for venues, screens and movies
- Added `POST /api/admin/venues`, `POST /api/admin/venues/{venueId}/screens`, `POST /api/admin/movies` and `GET /api/cities`, with request and response DTOs as records. Creating a screen saves the screen and all its seats in one transaction; an 8 x 12 layout gave 96 rows in `seats`.
- `GlobalExceptionHandler` extends `ResponseEntityExceptionHandler`, so my errors (400, 404, 409) and Spring's own (broken JSON, unknown enum value) all come back as `application/problem+json`. Validation errors list each field, for example `rows[0].seatCount`.
- Bean Validation can't see across list items, so two rows with the same label ("A" and "a") are checked in the service and return 400. Without the check, the database's UNIQUE constraint would turn it into a 500.
- Added springdoc-openapi 3.3.1 (the 3.x line is for Spring Boot 4). Swagger UI is at `/swagger-ui.html`.

## Day 4: Register and login
- Added Spring Security with the OAuth2 Resource Server. `POST /api/auth/register` stores a BCrypt hash and returns 409 for a taken email; `POST /api/auth/login` returns an HS256 JWT valid for 1 hour, with `sub` = user ID and a `roles` claim. Every other non-public endpoint now returns 401 without a valid token, and a token with a changed signature is rejected.
- `JWT_SECRET` has no default. The app refuses to start without it, or if it isn't Base64 or is shorter than 32 bytes. Tests use a test-only key in `application-test.yml` with `@ActiveProfiles("test")`.
- Broke: registering `"  Asha@Example.com "` returned 400, because `@Email` runs before the service trims and lowercases. Fixed by stripping the email in the record's compact constructor, which runs during JSON parsing, before validation.
- A wrong email and a wrong password return the same 401, and an unknown email is still checked against a dummy BCrypt hash, so response times don't reveal which emails are registered.
- Added the `Clock` bean (planned for Day 7) now, because the token service needs the current time.

## Day 5: Roles, admin account, CORS
- A `JwtAuthenticationConverter` turns the token's `roles` claim into `ROLE_USER` / `ROLE_ADMIN`; by default Spring only reads `scope`. `/api/admin/**` needs `hasRole("ADMIN")`. Checked: no token gives 401, a USER token 403, the ADMIN token 201.
- The admin account is created at startup from `ADMIN_EMAIL` and `ADMIN_PASSWORD`. Neither set: skipped. Only one set: the app refuses to start. Account already exists: left unchanged. The password is never logged. Register can only create USER accounts.
- `GET /api/users/me` reads the user ID from the token's `sub` claim, which the security filters have already verified.
- CORS allows `http://localhost:5173` and `FRONTEND_URL`. A trailing slash in `FRONTEND_URL` is stripped, because browsers send the origin without one and it would never match. Checked with preflight requests: both origins are allowed, any other gets 403.
- Nothing broke today.

## Day 6: Shows
- `POST /api/admin/shows` checks that the movie and screen exist, sets `end_time` = start + duration + 15 minutes for cleaning, and returns 409 if another show on the screen overlaps (`aStart < bEnd && bStart < aEnd`; shows that only touch are allowed). The screen row is locked (`SELECT ... FOR NO KEY UPDATE`) during the check, so two admins can't create overlapping shows at the same moment.
- The show's seats go in with one `INSERT INTO show_seats ... SELECT ... FROM seats` statement: 96 rows (72 REGULAR at ₹200, 24 PREMIUM at ₹350) from one SQL statement, instead of 96 inserts.
- `GET /api/shows` returns upcoming shows, earliest first, filtered by city, IST date and movie, in a `PageResponse`. The IST date becomes a UTC range: 12 Jan IST is 11 Jan 18:30 UTC to 12 Jan 18:30 UTC.
- Broke: the list failed with `could not determine data type of parameter $2`. The query had `:to is null` for an optional end date, and the PostgreSQL driver sends timestamps without a type, so PostgreSQL couldn't type a parameter that is only compared with NULL. Fixed by always passing an end date (`9999-12-31` when no date is given).
- N+1, measured with `logging.level.org.hibernate.SQL=DEBUG`, each show with a different movie: the plain query ran 5 SQL statements for 2 shows and 25 for 20 (1 for the list, then one for each show's movie, plus each screen and venue). With `JOIN FETCH` for movie, screen and venue: 1 statement for 2 shows and 1 for 20. Paging adds a separate count query when there is more than one page.

## Day 7: Seat map and catch-up
- `GET /api/shows/{showId}/seats` returns every seat with `showSeatId`, row, number, type, price and status, from one query that joins `show_seats` to `seats` and selects only those columns into a record. Ordered by row and number, so rows created as H, G, A...F still come back A to H.
- A HELD seat whose `hold_expires_at` has passed is returned as AVAILABLE, checked against the `Clock` at read time. Checked by setting seats by hand: A1 held with an expired hold showed AVAILABLE, A2 held with 9 minutes left showed HELD, A3 showed BOOKED.
- Catch-up: no code calls `Instant.now()`; everything asks the `Clock` bean (added on Day 4). Started the README with headings only.
- Nothing broke today.

## Day 8: The naive hold, and the bug
- `POST /api/bookings` holds 1 to 10 seats for 10 minutes and returns 201 with a `Location` header. This first version checks in Java that every seat is AVAILABLE, then creates the booking and sets the seats to HELD. Taken seats return 409 "Seats unavailable"; duplicate or foreign seat IDs return 400; an unknown show returns 404.
- `SeatHoldConcurrencyTests`: 50 users, 50 threads released together by a `CountDownLatch`, all holding the same seat against a real PostgreSQL. Expected exactly 1 success. Got **10 successes and 40 "seat unavailable"**: ten bookings now each think they hold one seat.
- Why 10: that is Hikari's default connection pool size, so only 10 transactions run at once. All 10 read the seat as AVAILABLE before any of them committed. Their UPDATEs then ran one after another (PostgreSQL makes each wait for the row lock), but the UPDATE has no condition on the status, so each one overwrote the previous hold. The other 40 threads were still waiting for a connection; by the time they got one, the seat was HELD and the Java check failed. With the pool at 20 the test got 20 winners, and at 30, 30.
- The root cause is check-then-act: under READ COMMITTED, reading a row doesn't lock it, so the check and the update aren't one step. The test fails on purpose; Day 9 fixes the hold.
