# MySQL Workbench & JDBC Setup Guide for V-RentFleet

Follow these 4 simple steps to connect **V-RentFleet** to your local **MySQL 8.0** and **MySQL Workbench 8.0**.

---

## Step 1: Create the Database & Tables in MySQL Workbench
1. Open **MySQL Workbench 8.0** and click your local MySQL connection (`Local instance MySQL80`, username `root`).
2. Enter your MySQL root password to open the query editor.
3. Click **File → Open SQL Script...** and select:
   - `d:\V-RentFleet\database\schema.sql`
4. Click the **Lightning Bolt (⚡ Execute)** button to create the `v_rentfleet` database and its 4 tables (`vehicles`, `customers`, `rentals`, `bills`).
5. *(Optional but recommended)* Open and execute `d:\V-RentFleet\database\seed_data.sql` the same way to load sample Sedans, SUVs, Hatchbacks, Bikes, Customers, and Bookings.
6. In the left **Schemas** panel, click the refresh icon (`↻`) — you should now see **`v_rentfleet`** with 4 tables.

---

## Step 2: Update `database\db.properties`
Open `d:\V-RentFleet\database\db.properties` and set your MySQL `root` password:

```properties
db.url=jdbc:mysql://localhost:3306/v_rentfleet?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=YOUR_ACTUAL_PASSWORD
```
*(If your MySQL runs on a port other than `3306`, update `3306` in `db.url`.)*

---

## Step 3: Add the MySQL JDBC Connector JAR (`mysql-connector-j`)
1. Download **MySQL Connector/J** (Platform Independent ZIP) from:  
   https://dev.mysql.com/downloads/connector/j/
2. Extract the ZIP file and copy `mysql-connector-j-*.jar` into:
   ```text
   d:\V-RentFleet\lib\
   ```

---

## Step 4: Compile & Run (No IDE Needed)
Open **Command Prompt** inside `d:\V-RentFleet`:

```bat
build.bat
run.bat
```

If everything is set up properly, you will see:
```text
[OK] Connected to MySQL database successfully.
```
And the **V-RentFleet** Main Menu will appear!
