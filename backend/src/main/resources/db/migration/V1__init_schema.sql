CREATE TABLE users (
    id            BIGSERIAL    PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,            -- stored lowercased
    password_hash VARCHAR(100) NOT NULL,                   -- BCrypt hash, never the password
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE venues (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    city       VARCHAR(100) NOT NULL,
    address    VARCHAR(300),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_venues_city ON venues (city);

CREATE TABLE screens (
    id       BIGSERIAL   PRIMARY KEY,
    venue_id BIGINT      NOT NULL REFERENCES venues (id),
    name     VARCHAR(50) NOT NULL,
    UNIQUE (venue_id, name)
);

CREATE TABLE seats (
    id          BIGSERIAL   PRIMARY KEY,
    screen_id   BIGINT      NOT NULL REFERENCES screens (id),
    row_label   VARCHAR(3)  NOT NULL,
    seat_number INT         NOT NULL CHECK (seat_number > 0),
    seat_type   VARCHAR(20) NOT NULL CHECK (seat_type IN ('REGULAR', 'PREMIUM')),
    UNIQUE (screen_id, row_label, seat_number)
);

CREATE TABLE movies (
    id               BIGSERIAL    PRIMARY KEY,
    title            VARCHAR(200) NOT NULL,
    description      TEXT,
    language         VARCHAR(50)  NOT NULL,
    duration_minutes INT          NOT NULL CHECK (duration_minutes > 0),
    poster_url       VARCHAR(500),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE shows (
    id         BIGSERIAL   PRIMARY KEY,
    movie_id   BIGINT      NOT NULL REFERENCES movies (id),
    screen_id  BIGINT      NOT NULL REFERENCES screens (id),
    start_time TIMESTAMPTZ NOT NULL,
    end_time   TIMESTAMPTZ NOT NULL,                       -- start + duration + cleaning gap
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK (end_time > start_time)
);
CREATE INDEX idx_shows_screen_start ON shows (screen_id, start_time);
CREATE INDEX idx_shows_start ON shows (start_time);

CREATE TABLE bookings (
    id                BIGSERIAL   PRIMARY KEY,
    user_id           BIGINT      NOT NULL REFERENCES users (id),
    show_id           BIGINT      NOT NULL REFERENCES shows (id),
    status            VARCHAR(20) NOT NULL
                      CHECK (status IN ('PENDING_PAYMENT', 'CONFIRMED', 'CANCELLED', 'EXPIRED')),
    total_paise       BIGINT      NOT NULL CHECK (total_paise >= 0),
    expires_at        TIMESTAMPTZ NOT NULL,                -- end of the 10-minute hold
    payment_reference VARCHAR(100),
    created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    confirmed_at      TIMESTAMPTZ,
    cancelled_at      TIMESTAMPTZ
);
CREATE INDEX idx_bookings_user_created ON bookings (user_id, created_at DESC);
CREATE INDEX idx_bookings_pending_expiry ON bookings (expires_at) WHERE status = 'PENDING_PAYMENT';

-- Current state of every seat for every show.
-- The concurrency-safe hold query updates this table.
CREATE TABLE show_seats (
    id              BIGSERIAL   PRIMARY KEY,
    show_id         BIGINT      NOT NULL REFERENCES shows (id),
    seat_id         BIGINT      NOT NULL REFERENCES seats (id),
    price_paise     BIGINT      NOT NULL CHECK (price_paise >= 0),
    status          VARCHAR(20) NOT NULL CHECK (status IN ('AVAILABLE', 'HELD', 'BOOKED')),
    booking_id      BIGINT      REFERENCES bookings (id),  -- booking currently holding this seat
    hold_expires_at TIMESTAMPTZ,                           -- copy of bookings.expires_at
    UNIQUE (show_id, seat_id),
    CONSTRAINT show_seat_state_valid CHECK (
        (status = 'AVAILABLE' AND booking_id IS NULL     AND hold_expires_at IS NULL) OR
        (status = 'HELD'      AND booking_id IS NOT NULL AND hold_expires_at IS NOT NULL) OR
        (status = 'BOOKED'    AND booking_id IS NOT NULL)
    )
);
CREATE INDEX idx_show_seats_booking ON show_seats (booking_id);
CREATE INDEX idx_show_seats_hold_expiry ON show_seats (hold_expires_at) WHERE status = 'HELD';

-- Permanent record of which seats a booking had,
-- even after cancel or expiry releases them.
CREATE TABLE booking_seats (
    id           BIGSERIAL PRIMARY KEY,
    booking_id   BIGINT    NOT NULL REFERENCES bookings (id),
    show_seat_id BIGINT    NOT NULL REFERENCES show_seats (id),
    price_paise  BIGINT    NOT NULL CHECK (price_paise >= 0),
    UNIQUE (booking_id, show_seat_id)
);
