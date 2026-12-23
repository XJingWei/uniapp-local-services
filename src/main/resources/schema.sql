CREATE TABLE IF NOT EXISTS bookings (
    shop INT NOT NULL, visit_day DATE NOT NULL, visit_hour INT NOT NULL,
    guest VARCHAR(16) NOT NULL,
    PRIMARY KEY (shop, visit_day, visit_hour)
);
