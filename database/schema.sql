-- SlotSync Appointment & Multi-Service Booking System
-- MySQL Schema

DROP DATABASE IF EXISTS slotsync_system;
CREATE DATABASE slotsync_system;
USE slotsync_system;

-- USERS
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    mobile VARCHAR(20),
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN','STAFF','USER') NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- SUPPORT QUERIES (customer messages / email-style support)
CREATE TABLE support_queries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    subject VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    status ENUM('OPEN','RESOLVED') NOT NULL DEFAULT 'OPEN',
    reply TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    replied_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- SERVICES
CREATE TABLE services (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    duration_minutes INT NOT NULL DEFAULT 30,
    price DECIMAL(10,2) NOT NULL DEFAULT 0,
    status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- SLOTS
CREATE TABLE slots (
    id INT AUTO_INCREMENT PRIMARY KEY,
    service_id INT NOT NULL,
    slot_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    capacity INT NOT NULL DEFAULT 1,
    booked_count INT NOT NULL DEFAULT 0,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE
);

-- BOOKINGS
CREATE TABLE bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    service_id INT NOT NULL,
    slot_id INT NOT NULL,
    notes VARCHAR(500),
    status ENUM('PENDING','CONFIRMED','CANCELLED','COMPLETED') NOT NULL DEFAULT 'CONFIRMED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
    FOREIGN KEY (slot_id) REFERENCES slots(id) ON DELETE CASCADE
);

-- DEFAULT USERS
-- Admin -> admin / admin123
-- Demo  -> demo  / demo123
INSERT INTO users (name, username, email, mobile, password, role) VALUES
('System Admin', 'admin', 'admin@slotsync.local', '0000000000', 'admin123', 'ADMIN'),
('Demo User', 'demo', 'demo@slotsync.local', '9999999999', 'demo123', 'USER');

-- Sample support queries
INSERT INTO support_queries (user_id, subject, message, status) VALUES
(2, 'How do I cancel a booking?', 'Hello, I need help cancelling my booking. Please guide.', 'OPEN');

-- SAMPLE SERVICES
INSERT INTO services (name, category, duration_minutes, price, status) VALUES
('Deluxe Room',         'Hotel',        1440, 4500.00, 'ACTIVE'),
('Single Room',         'Hotel',        1440, 1800.00, 'ACTIVE'),
('Double Room',         'Hotel',        1440, 3000.00, 'ACTIVE'),
('Suite Room',          'Hotel',        1440, 8000.00, 'ACTIVE'),
('Banquet Hall',        'Hotel',        240,  12000.00,'ACTIVE'),
('General Physician',   'Healthcare',   30,   500.00,  'ACTIVE'),
('Dentist Consultation','Healthcare',   45,   800.00,  'ACTIVE'),
('Cardiologist',        'Healthcare',   45,   1500.00, 'ACTIVE'),
('Dermatologist',       'Healthcare',   30,   900.00,  'ACTIVE'),
('Physiotherapy',       'Healthcare',   60,   1200.00, 'ACTIVE'),
('Haircut',             'Salon',        30,   300.00,  'ACTIVE'),
('Facial Treatment',    'Salon',        60,   1200.00, 'ACTIVE'),
('Spa Massage',         'Salon',        90,   2500.00, 'ACTIVE'),
('Bridal Makeup',       'Salon',        120,  6000.00, 'ACTIVE'),
('Business Consulting', 'Consulting',   60,   2500.00, 'ACTIVE'),
('Legal Consultation',  'Consulting',   45,   1800.00, 'ACTIVE'),
('Tax Advisory',        'Consulting',   60,   2200.00, 'ACTIVE'),
('Personal Trainer',    'Fitness',      60,   800.00,  'ACTIVE'),
('Yoga Class',          'Fitness',      45,   400.00,  'ACTIVE'),
('Nutrition Planning',  'Fitness',      45,   700.00,  'ACTIVE'),
('Math Class',          'Education',    60,   400.00,  'ACTIVE'),
('Science Class',       'Education',    60,   400.00,  'ACTIVE'),
('Language Coaching',   'Education',    60,   600.00,  'ACTIVE'),
('Career Counselling',  'Education',    45,   900.00,  'ACTIVE'),
('Car Wash',            'Vehicle',      45,   600.00,  'ACTIVE'),
('Car Service',         'Vehicle',      180,  2500.00, 'ACTIVE'),
('Bike Service',        'Vehicle',      90,   900.00,  'ACTIVE'),
('Airport Transfer',    'Travel',       60,   1200.00, 'ACTIVE'),
('Tour Planning',       'Travel',       90,   1800.00, 'ACTIVE'),
('Passport Assistance', 'Travel',       45,   1000.00, 'ACTIVE'),
('Bank Appointment',    'Banking',      30,   0.00,    'ACTIVE'),
('Loan Consultation',   'Banking',      45,   500.00,  'ACTIVE'),
('Home Cleaning',       'Home Service', 120,  1500.00, 'ACTIVE'),
('Appliance Repair',    'Home Service', 90,   1000.00, 'ACTIVE'),
('Event Photography',   'Event',        180,  7000.00, 'ACTIVE'),
('Venue Decoration',    'Event',        180,  9000.00, 'ACTIVE'),
('Mobile Repair',       'Electronics',  60,   700.00,  'ACTIVE'),
('Laptop Repair',       'Electronics',  90,   1500.00, 'ACTIVE');

-- AUTO-GENERATE SLOTS for today and the next 10 advance booking dates.
-- Today gets visible same-day slots. Each future day gets advance booking slots.
-- Uses recursive CTE (MySQL 8.0+). For older MySQL, run the equivalent procedure
-- below or use the "Generate Slots" button in the Manage Slots panel.
DELIMITER //
DROP PROCEDURE IF EXISTS seed_slots //
CREATE PROCEDURE seed_slots()
BEGIN
  DECLARE d INT DEFAULT 0;
  DECLARE max_d INT DEFAULT 11;
  DECLARE done_services BOOLEAN DEFAULT FALSE;
  DECLARE sid INT;
  DECLARE cur CURSOR FOR SELECT id FROM services WHERE status='ACTIVE';
  DECLARE CONTINUE HANDLER FOR NOT FOUND SET done_services = TRUE;

  WHILE d < max_d DO
    SET done_services = FALSE;
    OPEN cur;
    services_loop: LOOP
      FETCH cur INTO sid;
      IF done_services THEN LEAVE services_loop; END IF;
      INSERT INTO slots(service_id, slot_date, start_time, end_time, capacity) VALUES
        (sid, DATE_ADD(CURDATE(), INTERVAL d DAY), '09:00:00', '09:30:00', 2),
        (sid, DATE_ADD(CURDATE(), INTERVAL d DAY), '11:00:00', '11:30:00', 2),
        (sid, DATE_ADD(CURDATE(), INTERVAL d DAY), '14:00:00', '14:30:00', 3),
        (sid, DATE_ADD(CURDATE(), INTERVAL d DAY), '16:00:00', '16:30:00', 3),
        (sid, DATE_ADD(CURDATE(), INTERVAL d DAY), '18:00:00', '18:30:00', 2),
        (sid, DATE_ADD(CURDATE(), INTERVAL d DAY), '20:00:00', '20:30:00', 2);
    END LOOP;
    CLOSE cur;
    SET d = d + 1;
  END WHILE;
END //
DELIMITER ;

CALL seed_slots();
DROP PROCEDURE seed_slots;
