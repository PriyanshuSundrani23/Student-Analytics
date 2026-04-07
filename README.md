# 🎓 SmartStudentAnalytics

An advanced, production-grade Java Desktop Application designed for unified student enrollment management, database networking, and complex systems analytics.

## 📖 Overview
**SmartStudentAnalytics** handles full Create, Read, Update, and Delete (CRUD) operations for a centralized student registry. It completely sidesteps outdated local file-system databases, instead implementing a unified remote client architecture natively interfacing with a cloud SQL **Supabase** instance via PostgREST endpoints. 

Designed and coded entirely in "vanilla" Java without heavy frameworks like Spring or Hibernate, the project proves deep fundamental understanding of the core Java ecosystem, native multi-threading bounds, explicit database abstraction models, and robust user interface layouts.

---

## 🌟 Core Features

- **Secured Authentication Hub**: A login screen safely authenticates user logic against a remote database schema explicitly masking outputs and limiting entry payloads safely.
- **Dynamic Graphical User Interface (GUI)**: Utilizes native **Java Swing** elements bound strictly to custom MVC layers preventing interface spaghetti.
- **Full Cloud CRUD Operations**: Maps robust Create, Read, Update, and Delete operations seamlessly scaling updates interactively between the SQL cloud target and local Java Application states locally. 
- **Real-time Table Manipulations**: Includes a dynamically sorting `JTable` paired internally with responsive regex-driven `TableRowSorter` inputs, allowing instantaneous data-filtering without firing redundant network queries. 
- **Analytics & Report Generation**: Uses Java 8+ Streams and Collection mapping logic to parse separate tables (Marks and Attendance) natively in-memory to generate actionable metrics like "At Risk Students" and "Performance Averages".
- **Local CSV Exporter**: Maps bounded `Student` arrays cleanly executing file stream drops explicitly converting application states into standard native `.csv` files automatically saving onto the system's hard drive securely. 
- **Thread-Safety & Parallel Execution**: Explicit GUI multithreading bypassing **EDT** (Event Dispatch Thread) blocking exceptions using `SwingWorker<T, V>` background execution routing wrappers natively returning payloads visually once connections complete.

---

## 🏗️ Architecture Design (MVC + DAO)

This application strictly enforces **Clean Architecture** patterns separating logical concerns definitively into localized packages.

1. **`model` Layer**: Contains the exact Object-Oriented implementations mirroring remote SQL data columns (`Student`, `User`, `Mark`, `Attendance`).
2. **`dao` Layer (Data Access Object)**: Houses strict Supabase POST/GET/PATCH/DELETE endpoints preventing arbitrary external classes from directly interacting with the network. Securely maps payloads into custom Java objects using the `Gson` library.
3. **`service` Layer**: Houses the isolated central business logic limiting user errors (validating strings against null injections) explicitly injecting `Dao` states cleanly isolating system logic.
4. **`ui` Layer**: Only cares about visual layouts, attaching Java Swing button listeners explicitly mapping into nested `service` endpoints seamlessly using `SwingWorker` multithreading to prevent screen freezes.
5. **`api` Layer**: Manages lower-level HTTP/HTTPS REST connections configured dynamically targeting Supabase endpoints with proper authentication headers.
6. **`util` Layer**: Contains standalone utility functionalities like CSV exporting and file formatting abstractions.
7. **`main` Layer**: Bootstraps the application, preparing the UI threads and executing the primary launch frame window structure smoothly.

---

## 📂 Project Structure

```text
Student-Analytics/
│
├── .gitignore
├── README.md
├── build_release.ps1                # PowerShell script to build standalone .EXE
├── run.ps1                          # PowerShell script for developer execution
├── src/
│   ├── api/
│   │   └── SupabaseClient.java      # Handles HTTP integration with Supabase
│   ├── dao/
│   │   ├── AttendanceDao.java       # Database access for attendance records
│   │   ├── MarkDao.java             # Database access for student marks
│   │   ├── StudentDao.java          # Database access for student profiles
│   │   └── UserDao.java             # Database access for user authentication
│   ├── main/
│   │   └── App.java                 # Entry-point for application bootstrap
│   ├── model/
│   │   ├── Attendance.java          # Attendance Data Model
│   │   ├── Mark.java                # Marks Data Model
│   │   ├── Student.java             # Student Data Model 
│   │   └── User.java                # Admin User Data Model
│   ├── service/
│   │   ├── AnalyticsService.java    # Business logic for data analysis
│   │   ├── StudentService.java      # Business logic regarding students
│   │   └── UserService.java         # Secure authentication checking
│   ├── ui/
│   │   ├── AnalyticsDialog.java     # Swing GUI for visual analysis
│   │   ├── DashboardFrame.java      # Main system interface frame
│   │   └── LoginFrame.java          # Authentication GUI portal
│   └── util/
│       └── CsvExportUtil.java       # Export functionality via FileStreams
└── lib/                             # External resources and .jar dependencies
```

---

## 💾 Database Schema (Supabase PostgreSQL)

The remote application structure is anchored heavily leveraging this fundamental target SQL script wrapping relational constraints safely:

```sql
CREATE TABLE users (
   id SERIAL PRIMARY KEY,
   username TEXT UNIQUE,
   password TEXT
);

CREATE TABLE students (
   id SERIAL PRIMARY KEY,
   name TEXT NOT NULL,
   course TEXT NOT NULL
);

CREATE TABLE marks (
   id SERIAL PRIMARY KEY,
   student_id INT REFERENCES students(id) ON DELETE CASCADE,
   subject TEXT,
   marks INT
);

CREATE TABLE attendance (
   id SERIAL PRIMARY KEY,
   student_id INT REFERENCES students(id) ON DELETE CASCADE,
   percentage INT
);
```

*(Note: Relational constraints ensure that removing a student cascades dynamically stripping invalid database nodes naturally preventing backend junk accumulation).*

---

## 🛠️ Prerequisites

To build, compile, and develop this application seamlessly across machines, ensure your local environment contains the following system packages:
- **Java SE Development Kit (JDK)**: Version 8 (1.8) or higher is recommended to safely execute Swing application threads natively.
- **PowerShell Runtime**: Used heavily to run execution scripts cleanly.
- **Gson Library**: Google's `gson-2.x.x.jar` file is required to bind response JSON strings natively into customized internal Java object classes locally.
- **Internet Socket**: The database resides fully inside the cloud. Working local Internet connections are mandatory during run-time operation flows completely.

---

## 📝 User Guide

1. **Authentication Flows**: Enter registered credential structures safely inside the main portal block. Rejected loops notify correctly visually terminating access paths.
2. **System Dashboard**: Valid authorizations load a dynamic grid immediately rendering remote cloud states seamlessly mapping active registries visually correctly.
3. **Registry Maintenance**: The operator dynamically pushes state patches like inserts or deletions interactively pressing main action bounds updating network states seamlessly concurrently without crashing main runtime logic loops safely. 
4. **Data Analytics Check**: Pressing upper navigation parameters loads separated popup layers querying complex tables merging calculations instantly calculating student performance risks directly visually.
5. **CSV Conversion Drops**: Instantly exporting `.csv` formats bounds standard network lists straight to hard drive states natively ready for excel modifications accurately bypassing copy-paste procedures perfectly manually.

---

## 🚀 Installation & Execution Instructions

This repository features two distinct execution pipelines mapping explicitly natively locally using PowerShell automation avoiding manual bloated structures:

### Option 1: Native Interactive Developer Run Script
To compile all active Java components, map exactly the `Gson` external package natively inside the local `lib` folder, and launch the UI:
1. Open PowerShell in the project directory.
2. Run standard loop:
```powershell
.\run.ps1
```

### Option 2: Build Native Standalone `.EXE` Release Wrapper
For industry-style distributions, the system compiles the environment actively looping logic structures into a custom target natively merging dependencies seamlessly deploying a native Windows executable completely bundling the Java JRE dependencies natively so users don't need Java installed:
```powershell
.\build_release.ps1
```
*(This produces the `SmartStudentAnalytics-Windows-Release.zip` archive dynamically ready for distribution).*

---

## 💡 Future Enhancements Roadmap
- [ ] Add encryption hashing to user passwords globally securely natively.
- [ ] Expand analytics generation to include historical attendance graphs safely charting out natively visually.
- [ ] Incorporate JasperReports explicitly generating native detailed PDF dumps.
- [ ] Integrate external notification bounds pushing custom SMTP warnings immediately emailing specific at-risk student accounts easily.

---
**Designed, Maintained, and Hand-Coded natively for advanced local Desktop Database Application concepts and constraints.**
