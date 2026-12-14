-- Gym Management System database setup
-- Uses the same key/column names referenced by this project's Express routes.
CREATE DATABASE IF NOT EXISTS gym_management;
USE gym_management;

CREATE TABLE IF NOT EXISTS members (
  member_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(120) NOT NULL,
  phone VARCHAR(25) NOT NULL,
  gender VARCHAR(20) DEFAULT '',
  age INT NULL,
  join_date DATE NULL,
  membership_type VARCHAR(30) DEFAULT 'Monthly'
);

CREATE TABLE IF NOT EXISTS trainers (
  trainer_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(120) DEFAULT '',
  phone VARCHAR(25) NOT NULL,
  specialization VARCHAR(100) DEFAULT '',
  salary DECIMAL(10,2) DEFAULT 0
);

CREATE TABLE IF NOT EXISTS payments (
  payment_id INT AUTO_INCREMENT PRIMARY KEY,
  member_id INT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  payment_date DATE NOT NULL,
  payment_method VARCHAR(30) DEFAULT 'Cash',
  CONSTRAINT fk_payments_member FOREIGN KEY (member_id)
    REFERENCES members(member_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS attendance (
  attendance_id INT AUTO_INCREMENT PRIMARY KEY,
  member_id INT NOT NULL,
  attendance_date DATE NOT NULL,
  check_in TIME NULL,
  status VARCHAR(20) DEFAULT 'Present',
  CONSTRAINT fk_attendance_member FOREIGN KEY (member_id)
    REFERENCES members(member_id) ON DELETE CASCADE
);
