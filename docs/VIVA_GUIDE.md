# V-RentFleet – Viva & Core Java Concept Guide

Use this sheet to explain the project architecture, database, and Core Java concepts during your viva.

---

## 1. Project Overview (30-Second Pitch)
**V-RentFleet** is a menu-driven **Core Java + MySQL (JDBC)** application for managing a vehicle rental fleet.  
It supports **Vehicle Management** (`Sedan`, `SUV`, `Hatchback`, `Bike`), **Customer Management**, **Rental Booking & Returns**, **Fleet Status Tracking**, **Billing & Receipt Export**, and an **Admin Dashboard**, backed by MySQL Workbench and a background overdue-monitor thread.

---

## 2. Clean Folder & Package Structure
- **Frontend (`src/com/vrentfleet/frontend/`)**
  - `Main.java` – Menu-driven CLI interface.
  - `InputHelper.java` – Validated `Scanner` console input helper.
- **Backend (`src/com/vrentfleet/backend/`)**
  - `model/` – OOP domain classes (`Billable`, `Vehicle`, `Sedan`, `SUV`, `Hatchback`, `Bike`, `Customer`, `Rental`, `Bill`).
  - `service/` – Business rules (`FleetService.java`).
  - `dao/` – JDBC SQL queries & transactions (`VehicleDAO`, `CustomerDAO`, `RentalDAO`, `BillingDAO`).
  - `thread/` – Background multithreading (`RentalMonitorThread.java`).
  - `exception/` – Custom checked exceptions (`VehicleNotAvailableException`, `InvalidBookingException`, `ResourceNotFoundException`).
  - `util/` – `DBConnection.java` and `FileReceiptHelper.java`.
- **Database (`database/`)** – `schema.sql`, `seed_data.sql`, `db.properties`.
- **Generated Output (`output/`)** – `output/receipts/` (`.txt` bills) and `output/logs/` (`activity.log`).
- **Libraries (`lib/`)** – MySQL Connector/J `.jar` driver.
- **Docs (`docs/`)** – Setup guide and this viva guide.

---

## 3. Core Java Concepts Used (Where to Point in Code)

| Concept | Where Implemented | How to Explain in Viva |
|---|---|---|
| **Encapsulation** | `backend/model/*` (`Vehicle`, `Customer`, `Rental`, `Bill`) | All fields are `private` and accessed safely through `public` getters and setters. |
| **Abstraction** | `Billable.java` (interface) & `abstract class Vehicle` | `Vehicle` defines the common template and `abstract String getCategoryDescription()`, while `Billable` enforces `calculateRentalCharge(int days)`. |
| **Inheritance** | `Sedan`, `SUV`, `Hatchback`, `Bike` `extends Vehicle` | All 4 vehicle types inherit common properties (`brand`, `dailyRate`, `status`) from `Vehicle` instead of duplicating fields. |
| **Method Overriding (Runtime Polymorphism)** | `calculateRentalCharge(int days)` & `getCategoryDescription()` in each subclass | Calling `vehicle.calculateRentalCharge(days)` runs different pricing rules depending on the actual object:<br>• **Sedan**: `(rate * days) + Rs. 200` comfort fee<br>• **SUV**: `(rate * days) * 1.10` (10% SUV surcharge)<br>• **Hatchback**: 5% discount when `days >= 3`<br>• **Bike**: `(rate * days) + Rs. 100` helmet/gear fee |
| **Method Overloading (Compile-time Polymorphism)** | `FleetService.bookVehicle(...)` & `VehicleDAO.searchVehicles(...)` | • `bookVehicle(vehicleId, customerId, days)` vs `bookVehicle(vehicleId, customerId, startDate, endDate)`<br>• `searchVehicles(String type)` vs `searchVehicles(double maxDailyRate)` |
| **Exception Handling** | `backend/exception/*`, `try-with-resources` | Custom checked exceptions handle business errors cleanly; `try-with-resources` automatically closes JDBC connections, statements, and file streams. |
| **Packages** | `frontend`, `backend.model`, `backend.dao`, `backend.service`, `backend.exception`, `backend.thread`, `backend.util` | Cleanly separates Frontend (CLI) from Backend (logic, threads, JDBC). |
| **Multithreading & Synchronization** | `RentalMonitorThread extends Thread` & `synchronized bookVehicle(...)` | • `RentalMonitorThread` runs as a background daemon thread checking every 30s for expired active rentals and flagging them `OVERDUE` in MySQL.<br>• `synchronized` on `bookVehicle` prevents two threads from booking the same vehicle simultaneously. |
| **JDBC & Transactions** | `DBConnection` + `backend/dao/*` | Uses `PreparedStatement` (prevents SQL injection) and JDBC transactions (`setAutoCommit(false)`, `commit()`, `rollback()`) so booking/returning updates both `rentals` and `vehicles` atomically. |
| **File Handling** | `FileReceiptHelper.java` | Uses `BufferedWriter`/`FileWriter` and `BufferedReader`/`FileReader` to export formatted bills to `output/receipts/bill_<id>.txt` and append events to `output/logs/activity.log`. |

---

## 4. Common Viva Questions & Short Answers

1. **Why did you use `PreparedStatement` instead of `Statement`?**  
   `PreparedStatement` prevents SQL Injection, precompiles the SQL query for better performance, and handles data types (`Date`, `double`, `String`) cleanly.

2. **Where did you use JDBC Transactions and why?**  
   In `RentalDAO.createRentalTransaction()` and `completeReturnTransaction()`. When booking a vehicle, we must both insert a row into `rentals` AND set `vehicles.status = 'RENTED'`. If one fails, `conn.rollback()` undoes everything so data never becomes inconsistent.

3. **How does Polymorphism work in your billing?**  
   `VehicleDAO.mapRowToVehicle()` returns a `Vehicle` reference pointing to a `Sedan`, `SUV`, `Hatchback`, or `Bike` object. When `FleetService` calls `vehicle.calculateRentalCharge(days)`, Java calls the subclass's overridden method at runtime.

4. **What does the background thread do?**  
   `RentalMonitorThread` runs in the background as a daemon thread, checks active rentals where `end_date < CURDATE()`, updates their status to `OVERDUE`, and logs the alert to `output/logs/activity.log`.
