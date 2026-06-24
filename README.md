# SmartStudent – Java-Based Student Management System

A complete **console-based Student Management System** built with:
- **Java** (JDK 8+)
- **JDBC** – connects Java to MySQL
- **MySQL** – stores all student data (run via XAMPP)

---

## Features

| Feature | Description |
|---|---|
| Admin Login | Username: `admin` Password: `admin123` (max 3 attempts) |
| Add Student | Name, Roll No, Department, Email, Phone, Marks |
| View All | Displays all students in a formatted table with grades |
| Update Student | Find by Roll No and update any field |
| Delete Student | Find by Roll No and confirm before deleting |
| Search | By Roll No, Name, Department, or Marks range |
| Statistics | Total students, highest/lowest/average marks, dept-wise count |
| Export CSV | Saves all records to `students_export.csv` |
| Grade Auto-calc | A+, A, B, C, D, F based on marks |

---

## Project File Structure

```
SmartStudent/
│
├── Main.java               ← Entry point (run this)
├── DatabaseConnection.java ← JDBC MySQL connection
├── Student.java            ← Model class (data blueprint)
├── StudentDAO.java         ← All SQL/CRUD operations
├── AdminService.java       ← Login validation
├── UI.java                 ← Console menus & user input
├── student.sql             ← Database setup script
└── README.md               ← This file
```

---

## How to Set Up & Run

### Step 1 – Install Tools
- [JDK 8+](https://www.oracle.com/java/technologies/downloads/)
- [XAMPP](https://www.apachefriends.org/) (for MySQL)
- [MySQL Connector/J JAR](https://dev.mysql.com/downloads/connector/j/) – download the ZIP, extract `mysql-connector-j-*.jar`

### Step 2 – Start XAMPP
1. Open XAMPP Control Panel
2. Click **Start** next to **Apache** and **MySQL**

### Step 3 – Create Database
1. Open browser → go to `http://localhost/phpmyadmin`
2. Click **SQL** tab
3. Copy and paste the entire contents of `student.sql`
4. Click **Go** to run it

### Step 4 – Add MySQL JAR to Project Folder
- Copy `mysql-connector-j-*.jar` (or `mysql-connector-java-*.jar`) into the `SmartStudent/` folder
- Rename it to `mysql-connector-java.jar` for simplicity

### Step 5 – Compile the Code
Open terminal/command prompt in the `SmartStudent/` folder:

**Windows:**
```bash
javac -cp ".;mysql-connector-java.jar" *.java
```

**Mac / Linux:**
```bash
javac -cp ".:mysql-connector-java.jar" *.java
```

### Step 6 – Run the Program
**Windows:**
```bash
java -cp ".;mysql-connector-java.jar" Main
```

**Mac / Linux:**
```bash
java -cp ".:mysql-connector-java.jar" Main
```

---

## Login Credentials

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `admin123` |

---

## Grade Scale

| Marks | Grade |
|---|---|
| 90 – 100 | A+ |
| 80 – 89  | A  |
| 70 – 79  | B  |
| 60 – 69  | C  |
| 50 – 59  | D  |
| Below 50 | F  |

---

## Database Schema

```sql
CREATE TABLE students (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100),
    roll_no    VARCHAR(20) UNIQUE,
    department VARCHAR(50),
    email      VARCHAR(100),
    phone      VARCHAR(15),
    marks      DOUBLE
);
```

---

## Common Errors & Fixes

| Error | Fix |
|---|---|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | mysql-connector-java.jar not in classpath |
| `Access denied for user 'root'` | Wrong MySQL password in `DatabaseConnection.java` |
| `Unknown database 'smartstudent'` | Run `student.sql` in phpMyAdmin first |
| `Communications link failure` | XAMPP MySQL not started |

---

*Project by: [Your Name] | SmartStudent v1.0*
