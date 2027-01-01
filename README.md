# Simple Expense & Daily Budget Tracker

A beginner-friendly full-stack web app built with **Java (Spring Boot)**, **HTML**, **CSS**, **Javascript**,and **MySQL**.

## Folder Structure
- `pom.xml` — Maven dependencies (Spring Web, Thymeleaf, JPA, MySQL)
- `src/main/java/com/tracker/ExpenseTrackerApplication.java` — Main Java file to run the app
- `src/main/java/com/tracker/model/Expense.java` — Database model (`expenses` table)
- `src/main/java/com/tracker/repository/ExpenseRepository.java` — MySQL CRUD operations
- `src/main/java/com/tracker/controller/ExpenseController.java` — URL routes (`/`, `/add`, `/delete/{id}`)
- `src/main/resources/templates/index.html` — Web page (HTML + Thymeleaf)
- `src/main/resources/static/css/style.css` — Styling (CSS)
- `src/main/resources/application.properties` — MySQL connection settings
- `database/schema.sql` — SQL file to create the database
- `Dockerfile` — Used to deploy online and get a public link

## How to Run in Eclipse
1. **Create Database in MySQL:**
   Run `database/schema.sql` in MySQL Workbench (or run `CREATE DATABASE expense_tracker_db;`).
2. **Import into Eclipse:**
   - Open Eclipse.
   - Go to **File → Import... → Maven → Existing Maven Projects** → click **Next**.
   - Click **Browse...** and select this `expense-tracker` folder.
   - Click **Finish** and wait 1–2 minutes for Maven to download dependencies.
3. **Add Your MySQL Password:**
   - Open `src/main/resources/application.properties`.
   - Replace `YOUR_MYSQL_PASSWORD` with your real MySQL root password and save (`Ctrl + S`).
4. **Run the Project:**
   - Open `src/main/java/com/tracker/ExpenseTrackerApplication.java`.
   - Right-click → **Run As → Java Application**.
   - Wait until the Console shows `Started ExpenseTrackerApplication`.
5. **Open in Chrome:**
   - Go to `http://localhost:8080`.
