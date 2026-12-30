CREATE TABLE IF NOT EXISTS slots (
    id       INT PRIMARY KEY,
    capacity INT NOT NULL CHECK (capacity > 0)
);

CREATE TABLE IF NOT EXISTS bookings (
    slot_id      INT NOT NULL REFERENCES slots(id),
    candidate_id INT NOT NULL,
    PRIMARY KEY (slot_id, candidate_id)
);

INSERT INTO slots (id, capacity)
VALUES (1, 2), (2, 1), (3, 5)
ON CONFLICT DO NOTHING;

CREATE TABLE IF NOT EXISTS users (
    id            SERIAL PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL
);