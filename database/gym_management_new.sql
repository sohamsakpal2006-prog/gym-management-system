CREATE DATABASE IF NOT EXISTS gym_management_new;
USE gym_management_new;

CREATE TABLE IF NOT EXISTS members (
    member_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15),
    age INT,
    gender VARCHAR(10),
    membership_type VARCHAR(30),
    join_date DATE,
    fee DECIMAL(10,2),
    payment_status VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS trainers (
    trainer_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    specialization VARCHAR(100),
    salary DECIMAL(10,2)
);

CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    member_id INT,
    attendance_date DATE,
    status VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    member_id INT,
    amount DECIMAL(10,2),
    payment_date DATE,
    payment_status VARCHAR(20)
);
