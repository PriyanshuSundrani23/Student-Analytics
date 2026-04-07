# 🎓 SmartStudentAnalytics

An advanced, production-grade Java Desktop Application designed for unified student enrollment management, database networking, and complex systems analytics.

## 📖 Overview
**SmartStudentAnalytics** handles full Create, Read, Update, and Delete (CRUD) operations for a centralized student registry. It completely sidesteps outdated local file-system databases, instead implementing a unified remote client architecture natively interfacing with a cloud SQL **Supabase** instance via PostgREST endpoints. 

Designed natively entirely in "vanilla" Java without heavy frameworks like Spring or Hibernate, the project proves deep fundamental understanding of the core Java ecosystem, native multi-threading bounds, explicit database abstraction models, and robust user interface layouts.

---

## 🌟 Core Features

- **Secured Authentication Hub**: A login screen safely authenticates user logic against a remote database schema explicitly masking outputs and limiting entry payloads safely.
- **Dynamic Graphical User Interface (GUI)**: Utilizes native **Java Swing** elements bound strictly to custom MVC layers preventing interface spaghetti.
- **Full Cloud CRUD Operations**: Maps robust Create, Read, Update, and Delete operations seamlessly scaling updates interactively between the SQL cloud target and local Java Application states locally. 
- **Real-time Table Manipulations**: Includes a dynamically sorting `JTable` paired internally with responsive regex-driven `TableRowSorter` inputs, allowing instantaneous data-filtering without firing redundant network queries. 
- **Analytics & Report Generation**: Uses Java 8+ Streams and Collection mapping logic to parse separate tables (Marks and Attendance) natively in-memory to generate actionable metrics like "At Risk Students" and "Performance Averages".
- **Local CSV Exporter**: Maps bounded `Student` arrays cleanly executing file stream drops explicitly converting application states into standard native `.csv` files automatically saving onto the system's hard drive securely. 

---

## 🏗️ Architecture Design (MVC + DAO)

This application strictly enforces **Clean Architecture** patterns separating logical concerns definitively into localized packages.

1. **`model` Layer**: Contains the exact Object-Oriented implementations mirroring remote SQL data columns (`Student`, `User`, `Mark`, `Attendance`).
2. **`dao` Layer (Data Access Object)**: Houses strict Supabase POST/GET/PATCH/DELETE endpoints preventing arbitrary external classes from directly interacting with the network. Securely maps payloads into custom Java objects using the `Gson` library.
3. **`service` Layer**: Houses the isolated central business logic limiting user errors (validating strings against null injections) explicitly injecting `Dao` states cleanly isolating system logic.
4. **`ui` Layer**: Only cares about visual layouts, attaching Java Swing button listeners explicitly mapping into nested `service` endpoints seamlessly using `SwingWorker` multithreading to prevent screen freezes.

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
   student_id INT REFERENCES students(id),
   subject TEXT,
   marks INT
);

CREATE TABLE attendance (
   id SERIAL PRIMARY KEY,
   student_id INT REFERENCES students(id),
   percentage INT
);
```

---

## 🛡️ Thread-Safety & Parallel Execution

One of the largest robust implementations natively handled in the client application architecture is explicit GUI multithreading bypassing **EDT** (Event Dispatch Thread) blocking exceptions.

When querying the remote Supabase API across the network, executing logic on the standard application thread would freeze the visual window, hanging the entire operating system program loop. This project successfully implements continuous dynamic `SwingWorker<T, V>` background execution routing wrappers natively, returning payloads visually once connections safely complete!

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
*(This produces the `SmartStudentAnalytics-Windows-Release.zip` archive dynamically natively limiting bounds ready for zero-configuration GitHub release distributions).*

---
**Designed, Maintained, and Hand-Coded natively for advanced local Desktop Database Application concepts and constraints.**

The .EXE release can be donwloaded from github.
