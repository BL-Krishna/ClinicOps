-- ============================================================
-- ClinicOps Database Setup Script
-- Run ONCE as MySQL root user before starting the application:
--   mysql -u root -p < src/main/resources/schema.sql
-- ============================================================

-- Create database and user
CREATE DATABASE IF NOT EXISTS clinicops_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'clinicops_user'@'localhost' IDENTIFIED BY 'clinicops_pass';
GRANT ALL PRIVILEGES ON clinicops_db.* TO 'clinicops_user'@'localhost';
FLUSH PRIVILEGES;

USE clinicops_db;

-- Doctors table
CREATE TABLE IF NOT EXISTS doctors (
    id             VARCHAR(10)  NOT NULL PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    specialization VARCHAR(50)  NOT NULL,
    experience     INT          NOT NULL,
    shift          VARCHAR(20)  NOT NULL
);

-- Doctor booked slots (one-to-many: each slot is a separate row)
CREATE TABLE IF NOT EXISTS doctor_slots (
    id        INT          AUTO_INCREMENT PRIMARY KEY,
    doctor_id VARCHAR(10)  NOT NULL,
    slot      VARCHAR(30)  NOT NULL,
    CONSTRAINT fk_doctor_slots FOREIGN KEY (doctor_id)
        REFERENCES doctors(id) ON DELETE CASCADE
);

-- Patients table
CREATE TABLE IF NOT EXISTS patients (
    id     VARCHAR(10)  NOT NULL PRIMARY KEY,
    name   VARCHAR(100) NOT NULL,
    gender VARCHAR(20)  NOT NULL,
    age    INT          NOT NULL,
    mobile VARCHAR(15)  NOT NULL UNIQUE
);

-- Appointments table
CREATE TABLE IF NOT EXISTS appointments (
    id         INT         AUTO_INCREMENT PRIMARY KEY,
    patient_id VARCHAR(10) NOT NULL,
    doctor_id  VARCHAR(10) NOT NULL,
    slot       VARCHAR(30) NOT NULL,
    CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT fk_appt_doctor  FOREIGN KEY (doctor_id)  REFERENCES doctors(id)
);
