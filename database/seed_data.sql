-- ============================================================
-- V-RentFleet : Sample Seed Data for Testing & Demo
-- Run schema.sql first, then run this script in MySQL Workbench
-- ============================================================

USE v_rentfleet;

-- Sample Vehicles (Sedan, SUV, Hatchback, Bike)
INSERT INTO vehicles (registration_no, brand, model_name, vehicle_type, daily_rate, fuel_type, seating_capacity, status) VALUES
('MH12AB1001', 'Honda', 'City', 'SEDAN', 2200.00, 'Petrol', 5, 'AVAILABLE'),
('MH12AB1002', 'Hyundai', 'Verna', 'SEDAN', 2100.00, 'Diesel', 5, 'AVAILABLE'),
('MH12CD2001', 'Toyota', 'Fortuner', 'SUV', 4500.00, 'Diesel', 7, 'AVAILABLE'),
('MH12CD2002', 'Mahindra', 'XUV700', 'SUV', 3800.00, 'Petrol', 7, 'RENTED'),
('MH12EF3001', 'Maruti', 'Swift', 'HATCHBACK', 1400.00, 'Petrol', 5, 'AVAILABLE'),
('MH12EF3002', 'Tata', 'Altroz', 'HATCHBACK', 1500.00, 'CNG', 5, 'MAINTENANCE'),
('MH12GH4001', 'Royal Enfield', 'Classic 350', 'BIKE', 900.00, 'Petrol', 2, 'AVAILABLE'),
('MH12GH4002', 'Yamaha', 'MT-15', 'BIKE', 800.00, 'Petrol', 2, 'AVAILABLE');

-- Sample Customers
INSERT INTO customers (full_name, phone, email, license_no, address) VALUES
('Aarav Sharma', '9876543210', 'aarav@example.com', 'DL-MH12-2021001', 'Kothrud, Pune'),
('Priya Verma', '9822011223', 'priya@example.com', 'DL-MH12-2022045', 'Baner, Pune'),
('Rohan Kulkarni', '9765432109', 'rohan@example.com', 'DL-MH14-2020099', 'Wakad, Pune');

-- Sample Active Rental (for vehicle_id 4 = Mahindra XUV700)
INSERT INTO rentals (vehicle_id, customer_id, start_date, end_date, actual_return_date, status) VALUES
(4, 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 2 DAY), NULL, 'ACTIVE');

-- Sample Completed Rental & Paid Bill (historical data for Dashboard revenue)
INSERT INTO rentals (vehicle_id, customer_id, start_date, end_date, actual_return_date, status) VALUES
(1, 2, DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_SUB(CURDATE(), INTERVAL 4 DAY), DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'RETURNED');

INSERT INTO bills (rental_id, rental_days, base_amount, late_fee, discount_amount, tax_amount, total_amount, payment_method, payment_status) VALUES
(2, 3, 7200.00, 0.00, 0.00, 360.00, 7560.00, 'UPI', 'PAID');
