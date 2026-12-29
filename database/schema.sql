CREATE DATABASE silly_skies;
USE silly_skies;

-- Replace the password, then set the same value in DB_PASSWORD
CREATE USER 'silly_skies'@'localhost' IDENTIFIED BY 'change-this-password';
GRANT SELECT, INSERT, UPDATE, DELETE ON silly_skies.* TO 'silly_skies'@'localhost';

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL, -- PBKDF2 hash
    user_type VARCHAR(20) NOT NULL DEFAULT 'user',
    email VARCHAR(255),
    house_address VARCHAR(255),
    passport_number VARCHAR(20)
);

CREATE TABLE employees (
    employee_id VARCHAR(100) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL -- PBKDF2 hash
);

-- One row per aircraft
CREATE TABLE flight_details (
    flight_num VARCHAR(20) PRIMARY KEY,
    model VARCHAR(50),
    luggage_capacity INT,
    passenger_capacity INT
);

-- One row per scheduled journey
CREATE TABLE travel_details (
    travel_id INT PRIMARY KEY AUTO_INCREMENT,
    flight_num VARCHAR(20),
    departure_location VARCHAR(100),
    arrival_location VARCHAR(100),
    departure_time DATETIME,
    arrival_time DATETIME,
    available_seats INT NOT NULL,
    FOREIGN KEY (flight_num) REFERENCES flight_details(flight_num)
);

CREATE TABLE ticket_details (
    ticket_number INT AUTO_INCREMENT PRIMARY KEY,
    passenger_name VARCHAR(255) NOT NULL,
    passport_number VARCHAR(20) NOT NULL,
    travel_id INT NOT NULL,
    flight_num VARCHAR(20),
    seat_number VARCHAR(10),
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (travel_id) REFERENCES travel_details(travel_id),
    FOREIGN KEY (flight_num) REFERENCES flight_details(flight_num)
);

-- The payment screen is a demo. Full card numbers are never stored.
CREATE TABLE payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    card_last4 CHAR(4) NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
