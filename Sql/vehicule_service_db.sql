-- Creates the database (only if it does not exist yet)
CREATE DATABASE IF NOT EXISTS vehicle_service_db;

-- Tells MySQL to work inside that database
USE vehicle_service_db;

-- One row = one service booking
CREATE TABLE IF NOT EXISTS service_booking (
    booking_id           INT AUTO_INCREMENT PRIMARY KEY,  -- MySQL creates the number
    customer_id          VARCHAR(20)  NOT NULL,
    customer_name        VARCHAR(100) NOT NULL,
    phone_number         VARCHAR(20)  NOT NULL,
    vehicle_registration VARCHAR(20)  NOT NULL,
    vehicle_model        VARCHAR(100) NOT NULL,
    service_type         VARCHAR(50)  NOT NULL,
    appointment_date     DATE         NOT NULL,
    appointment_time     VARCHAR(10)  NOT NULL
);

-- To check the saved data:
-- SELECT * FROM service_booking;