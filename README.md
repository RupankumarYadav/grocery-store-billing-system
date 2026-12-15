# Grocery Store Billing System (Java Swing + MySQL + JDBC)

## Requirements
- JDK 17 or newer (tested on JDK 21)
- MySQL Server 8.0 + MySQL Workbench
- MySQL Connector/J jar (mysql-connector-j-8.x.jar)

## Setup
1. Open MySQL Workbench and run `sql/grocery_db.sql` (creates `grocery_db` with sample data).
2. Open `src/com/grocery/db/DBConnection.java` and set your MySQL username/password (USER, PASS).
3. In IntelliJ IDEA / Eclipse: create a Java project from this folder, mark `src` as source folder,
   and add the MySQL Connector/J jar as a library.
4. Run `com.grocery.Main`.

## Login
- Admin   : admin   / admin123  (all modules)
- Cashier : cashier / cash123   (billing only)

Receipts are saved in the `bills` folder next to where the program runs.

## Command line (optional)
    javac -d out $(find src -name "*.java")
    java -cp out:mysql-connector-j-8.4.0.jar com.grocery.Main      (Linux/macOS)
    java -cp "out;mysql-connector-j-8.4.0.jar" com.grocery.Main    (Windows)
