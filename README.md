# Hospital Management System

A Java-based Hospital Management System built using **Core Java, JDBC, and MySQL**. The project manages patients, doctors, departments, hospital admissions, diagnoses, and doctor assignments through a structured layered architecture.

The system focuses on applying object-oriented programming principles, defensive domain validation, database connectivity, atomic transaction management, and clean separation of responsibilities.

## Features

### Patient Management
- Register, retrieve, update, and delete patient records across normalized tables (`persons` and `patients`).
- Filter patients by blood type and gender, and sort patients case-insensitively by name.
- Track patient blood types and emergency contact details with strict input validation.

### Doctor Management
- Register and manage doctors across `persons` and `doctors` tables.
- Enforce unique medical license numbers and validate department existence before creation or updates.
- Update doctor profiles and consultation fees, and activate or deactivate doctors.
- Filter doctors by department, specialization, and active status, or sort by consultation fee.

### Department Management
- Create, retrieve, update, and delete hospital departments.
- Prevent duplicate department names on creation and updates.
- Sort departments case-insensitively by name and view doctors associated with each department.

### Admission Management
- Admit patients and track admission and discharge timestamps.
- Enforce valid admission lifecycle state transitions:
  - `ADMITTED`
  - `ICU` (via controlled transfer)
  - `DISCHARGED`
- Calculate patient stay duration and estimate admission costs using `BigDecimal`.

### Diagnosis Management
- Record diagnoses linked to valid patient admissions.
- Retrieve diagnoses by admission, update diagnosis records, and delete diagnoses.

### Doctor Assignment Management
- Assign active doctors to active patient admissions (`ADMITTED` or `ICU`).
- Release doctors from active assignments while preserving full assignment history.
- Automatically release all active doctor assignments within a single transaction when a patient is discharged.

### Reports and Statistics
- **Patient Report:** Total patients and distribution by gender and blood type.
- **Doctor Report:** Total, active, and inactive doctors, distribution by specialization, and average consultation fee.
- **Department Report:** Total departments, total doctors per department, and active doctors per department.
- **Admission Report:** Total and active admissions, breakdown by status, rounded average stay days, and total estimated admission cost.
- **Hospital Summary Report:** Consolidated general report combining all domain statistics.

## Technologies Used

- Java
- JDBC (Java Database Connectivity)
- MySQL
- MySQL Connector/J
- Object-Oriented Programming (OOP)
- Java Collections Framework
- Lambda Expressions & Stream API
- Java Time API (`LocalDate`, `LocalDateTime`) & `BigDecimal`
- IntelliJ IDEA
- Git & GitHub

## Project Architecture

The project follows a layered architecture to separate persistence logic, business validation, multi-entity workflows, and analytical reporting.

```text
src/
├── com/
│   └── hospital/
│       ├── application/
│       │   └── Main.java
│       │
│       ├── config/
│       │   └── DatabaseConnection.java
│       │
│       ├── model/
│       │   ├── enums/
│       │   │   ├── AdmissionStatus.java
│       │   │   ├── BloodType.java
│       │   │   └── Gender.java
│       │   ├── Person.java
│       │   ├── Patient.java
│       │   ├── Doctor.java
│       │   ├── Department.java
│       │   ├── Admission.java
│       │   ├── Diagnosis.java
│       │   └── DoctorAssignment.java
│       │
│       ├── dao/
│       │   ├── PatientDAO.java
│       │   ├── DoctorDAO.java
│       │   ├── DepartmentDAO.java
│       │   ├── AdmissionDAO.java
│       │   ├── DiagnosisDAO.java
│       │   └── DoctorAssignmentDAO.java
│       │
│       ├── service/
│       │   ├── PatientService.java
│       │   ├── DoctorService.java
│       │   ├── DepartmentService.java
│       │   ├── AdmissionService.java
│       │   ├── DiagnosisService.java
│       │   └── DoctorAssignmentService.java
│       │
│       ├── workflow/
│       │   ├── WorkflowTransaction.java
│       │   ├── PatientWorkflow.java
│       │   ├── DoctorWorkflow.java
│       │   ├── DepartmentWorkflow.java
│       │   ├── AdmissionWorkflow.java
│       │   ├── DiagnosisWorkflow.java
│       │   └── DoctorAssignmentWorkflow.java
│       │
│       └── report/
│           ├── PatientReport.java
│           ├── DoctorReport.java
│           ├── DepartmentReport.java
│           ├── AdmissionReport.java
│           └── HospitalReport.java
│
└── config/
    └── database.properties.example

```

### Architecture Layers

| Layer | Responsibility |
| --- | --- |
| Config | Loads externalized database credentials and manages JDBC connections. |
| Model | Encapsulates domain entities, enums, state transitions, and field-level validation. |
| DAO | Executes parameterized SQL queries and maps `ResultSet` rows to domain objects. |
| Service | Enforces single-entity business rules, uniqueness checks, filtering/sorting, and atomic CRUD transactions. |
| Workflow | Coordinates cross-entity business processes (such as patient discharge) using nested-aware transactions (`WorkflowTransaction`). |
| Report | Aggregates domain data using Stream API and `BigDecimal` to generate analytical summaries. |
| Application | Serves as the entry point to run end-to-end tests and demonstrate system workflows. |

## Database Design

The project uses a MySQL database named `HospitalManagementDB`.

It contains seven main tables:

| Table | Description |
| --- | --- |
| `persons` | Stores shared personal attributes for patients and doctors. |
| `patients` | Stores patient-specific medical and emergency contact details. |
| `departments` | Stores hospital departments and locations. |
| `doctors` | Stores doctor-specific specialization, license, fee, and status data. |
| `admissions` | Stores patient admission records, room assignments, daily costs, and statuses. |
| `diagnoses` | Stores medical diagnoses linked to admissions. |
| `doctor_assignments` | Tracks doctor-to-admission assignments and release timestamps. |

### Database Design Highlights

* Enforces data integrity with primary keys, foreign key constraints, unique constraints, and check constraints.
* Applies a normalized table-per-subtype relational design mirrored by an abstract `Person` superclass in Java.
* Supports multiple admissions per patient and preserves complete doctor assignment history.
* Uses indexes on frequently queried foreign keys and lookup columns.

## Project Setup

### 1. Clone the Repository

Branch URL: https://github.com/OmarMattarDev/HospitalManagementSystem/tree/jdbc-rebuild

git clone -b jdbc-rebuild https://github.com/OmarMattarDev/HospitalManagementSystem.git

Open the project in IntelliJ IDEA.

### 2. Create the MySQL Database

Open MySQL Workbench or another MySQL client and execute the SQL scripts in the following order:

1. `HospitalManagementDB/database_setup.sql`
2. `HospitalManagementDB/tables.sql`
3. `HospitalManagementDB/indexes.sql`

The `basic_queries.sql` file contains sample queries that can be executed after setting up the schema.

### 3. Configure Database Credentials

Inside `src/config/`, create a copy of:

`database.properties.example`

Name the copy:

`database.properties`

Update the configuration with your own MySQL credentials.

**Important:** Never commit your actual `database.properties` file or expose database passwords on GitHub.

### 4. Add MySQL Connector/J

Download MySQL Connector/J from the official MySQL website:

https://dev.mysql.com/downloads/connector/j/

Add the downloaded JAR file to the project's dependencies in IntelliJ IDEA.

The project uses manually configured JDBC dependencies and does not require Maven.

### 5. Run the Application

Open:

`src/com/hospital/application/Main.java`

Run the `Main` class to execute the application tests and demonstrate the implemented features.

## Project Structure

```text
HospitalManagementSystem/
│
├── HospitalManagementDB/
│   ├── database_setup.sql
│   ├── tables.sql
│   ├── indexes.sql
│   └── basic_queries.sql
│
├── src/
│   ├── com/hospital/
│   │   ├── application/
│   │   ├── config/
│   │   ├── dao/
│   │   ├── model/
│   │   ├── report/
│   │   ├── service/
│   │   └── workflow/
│   │
│   └── config/
│       └── database.properties.example
│
├── .gitignore
└── README.md

```

## Key Concepts Applied

* Object-Oriented Programming (Inheritance, Polymorphism, Encapsulation).
* Abstract Classes and Enums.
* Defensive Domain Modeling & State Transition Enforcement.
* JDBC Connectivity with `PreparedStatement` and `ResultSet`.
* Data Access Object (DAO) Pattern & Layered Architecture.
* Transaction Management (`commit`, `rollback`, and nested-aware transaction propagation).
* Exception Handling and `try-with-resources`.
* Java Collections Framework, Lambda Expressions, and Stream API.
* Relational Database Normalization, Constraints, and Indexing.

## Author

**Omar Mattar**

Java Backend Development Learner

GitHub: https://github.com/OmarMattarDev

---

*This project was developed as a practical application of Java backend development concepts, combining object-oriented programming with JDBC and relational database management.*
