-- ============================================
-- Pick A Driver System - Database Setup Script
-- Run this script in MySQL once to set up the DB
-- ============================================

CREATE DATABASE IF NOT EXISTS pickadriverdb;
USE pickadriverdb;

-- USER table
CREATE TABLE IF NOT EXISTS USER (
    U_ID    INT AUTO_INCREMENT PRIMARY KEY,
    UNAME   VARCHAR(100) NOT NULL,
    U_PHO   VARCHAR(20)  NOT NULL,
    U_LOC   VARCHAR(100)
);

-- DRIVER table
CREATE TABLE IF NOT EXISTS DRIVER (
    D_ID    INT AUTO_INCREMENT PRIMARY KEY,
    DNAME   VARCHAR(100) NOT NULL,
    D_AGE   INT,
    GENDER  VARCHAR(10),
    D_DIST  VARCHAR(100),
    D_LOC   VARCHAR(100),
    D_PHO   VARCHAR(20)  NOT NULL,
    FARE    INT
);

-- REQUEST table
CREATE TABLE IF NOT EXISTS REQUEST (
    REQ_ID  INT AUTO_INCREMENT PRIMARY KEY,
    STATUS  VARCHAR(20) DEFAULT 'PENDING',
    U_ID    INT,
    D_ID    INT,
    DATE    DATETIME DEFAULT NOW(),
    FOREIGN KEY (U_ID) REFERENCES USER(U_ID)   ON DELETE CASCADE,
    FOREIGN KEY (D_ID) REFERENCES DRIVER(D_ID) ON DELETE CASCADE
);

-- Sample data (optional - remove if not needed)
INSERT IGNORE INTO USER (U_ID, UNAME, U_PHO, U_LOC) VALUES
(1, 'Alice', '9876543210', 'Chennai'),
(2, 'Bob',   '9123456789', 'Mumbai');

INSERT IGNORE INTO DRIVER (D_ID, DNAME, D_AGE, GENDER, D_DIST, D_LOC, D_PHO, FARE) VALUES
(1, 'Ravi Kumar', 30, 'Male',   'Chennai', 'Chennai', '9000000001', 150),
(2, 'Priya S',   27, 'Female', 'Mumbai',  'Mumbai',  '9000000002', 120);

SELECT 'Database setup complete!' AS Status;
