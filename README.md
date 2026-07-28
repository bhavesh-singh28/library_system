# Library Management System

A production-quality, console-based Library Management System written in Java, utilizing JDBC for MySQL database interactions, and managed via Maven. 

This project follows clean code conventions, SOLID design principles, and demonstrates fundamental Object-Oriented Programming (OOP) concepts.

---

## Technical Stack & Architecture

- **Language**: Java 11 (OpenJDK)
- **Database**: MySQL 9.7 (JDBC with try-with-resources and transactions)
- **Build Tool**: Maven 3.9
- **Testing**: JUnit 5 (automated integration test suite)

### Layered Architecture
The codebase is structured into separated packages to enforce separation of concerns:
- **`model`**: Domain entities representing core data structures.
- **`dao`**: Data Access Objects (interfaces and JDBC implementations) managing SQL transactions.
- **`service`**: Business logic, input validation checks, and fine calculation routines.
- **`database`**: Automated database schema checks and seeder operations.
- **`util`**: Reusable infrastructure helpers (Connection Manager, Date Arithmetic, Input Regex, Cryptography).
- **`exception`**: Custom checked and runtime exception definitions.
- **`main`**: The menu-driven console user interface.

---

## OOP & SOLID Implementation Map

### 1. Object-Oriented Programming (OOP)
- **Encapsulation**: All fields in model entities (e.g., `Book`, `Member`) are declared `private`, exposed only via public accessors (`getters` and `setters`) containing proper integrity checks.
- **Inheritance**: Subclasses `Admin` and `Librarian` inherit from the abstract base class `User`, sharing general login credentials.
- **Polymorphism**: The `User` base class declares abstract `displayDashboard()`, which is overridden dynamically by subclasses (`Admin` and `Librarian`) to show customized menus.
- **Abstraction**: Interfaces (e.g., `BookDAO`, `MemberService`) define contracts for data access and business actions, decoupling the CLI menus from underlying JDBC/SQL queries.
- **Composition**: The `IssuedBook` class compositionally encapsulates reference objects for both `Book` and `Member` rather than just foreign key primitives.

### 2. SOLID Principles
- **Single Responsibility Principle (SRP)**: Each class has a narrow scope. For example, `PasswordHasher` handles secure hashing, `BookDAOImpl` manages SQL executions, and `BookServiceImpl` handles validation.
- **Open/Closed Principle (OCP)**: New roles (e.g., `Guest`) can be introduced by subclassing `User` and adding a menu route without altering database authentication logic.
- **Liskov Substitution Principle (LSP)**: Anywhere `User` is required, subclasses `Admin` or `Librarian` can be passed without altering correctness.
- **Interface Segregation Principle (ISP)**: Database functions are split into small, domain-specific DAO interfaces (`BookDAO`, `MemberDAO`, `UserDAO`, `IssuedBookDAO`) rather than a single monolithic database handler.
- **Dependency Inversion Principle (DIP)**: Service components depend on abstraction interfaces (e.g., `BookDAO`) rather than concrete SQL implementations, allowing swapping the database provider in the future.

---

## Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    users {
        int id PK
        varchar username UK
        varchar password_hash
        varchar salt
        varchar email
        varchar phone
        varchar role
    }
    books {
        int id PK
        varchar isbn UK
        varchar title
        varchar author
        varchar publisher
        int published_year
        int total_copies
        int available_copies
    }
    members {
        int id PK
        varchar member_id UK
        varchar name
        varchar email UK
        varchar phone
        date registered_date
    }
    issued_books {
        int id PK
        int book_id FK
        int member_id FK
        date issue_date
        date due_date
        date return_date
        decimal fine_amount
    }
    books ||--o{ issued_books : "borrowed as"
    members ||--o{ issued_books : "borrowed by"
```

---

## Project Structure

```text
/Users/bhavesh/javaproject/
├── pom.xml                                   # Maven dependencies & build configurations
├── README.md                                 # Technical documentation
└── src
    ├── main
    │   ├── java
    │   │   └── com
    │   │       └── library
    │   │           ├── dao                   # Abstraction & JDBC layers
    │   │           │   ├── BookDAO.java
    │   │           │   ├── BookDAOImpl.java
    │   │           │   ├── IssuedBookDAO.java
    │   │           │   ├── IssuedBookDAOImpl.java
    │   │           │   ├── MemberDAO.java
    │   │           │   ├── MemberDAOImpl.java
    │   │           │   ├── UserDAO.java
    │   │           │   └── UserDAOImpl.java
    │   │           ├── database              # DB initialization runner
    │   │           │   └── DatabaseInitializer.java
    │   │           ├── exception             # Domain custom exceptions
    │   │           │   ├── BookNotFoundException.java
    │   │           │   ├── BookUnavailableException.java
    │   │           │   ├── DatabaseException.java
    │   │           │   ├── InvalidUserException.java
    │   │           │   └── MemberNotFoundException.java
    │   │           ├── main                  # App entry point
    │   │           │   └── Main.java
    │   │           ├── model                 # Domain objects & OOP subtypes
    │   │           │   ├── Admin.java
    │   │           │   ├── Book.java
    │   │           │   ├── IssuedBook.java
    │   │           │   ├── Librarian.java
    │   │           │   ├── Member.java
    │   │           │   └── User.java
    │   │           └── service               # Business rules & processes
    │   │           │   ├── BookService.java
    │   │           │   ├── BookServiceImpl.java
    │   │           │   ├── IssueService.java
    │   │           │   ├── IssueServiceImpl.java
    │   │           │   ├── MemberService.java
    │   │           │   ├── MemberServiceImpl.java
    │   │           │   ├── ReportService.java
    │   │           │   ├── ReportServiceImpl.java
    │   │           │   ├── UserService.java
    │   │           │   └── UserServiceImpl.java
    │   │           └── util                  # Utilities & Validators
    │   │               ├── DatabaseConnection.java
    │   │               ├── DateUtil.java
    │   │               ├── InputValidator.java
    │   │               └── PasswordHasher.java
    │   └── resources
    │       ├── db.properties                 # Connection credentials config
    │       ├── data.sql                      # Seeding comments reference
    │       └── schema.sql                    # SQL Tables creation script
    └── test
        └── java
            └── com
                └── library
                    └── service
                        └── IntegrationTest.java # JUnit 5 Integration test suite
```

---

## Input Validation Rules

The application validates data entries using regex and format bounds to maintain database integrity:
- **Email Validation**: Standard format check (`user@domain.com`). Optionally supports domain-specific matching.
- **Phone Number Validation**: Accepts optional leading `+` followed by 10 to 15 digits.
- **ISBN Validation**: Supports ISBN-10 and ISBN-13 formats (ignores dashes/spaces).
- **Year Bounds**: Book publication year must lie within the range 1000 to 2100.

---

## Setup & Running Instructions

### 1. Database Configuration
By default, the application connects to MySQL on localhost using `root` and no password. To update database credentials:
1. Open the [db.properties](file:///Users/bhavesh/javaproject/src/main/resources/db.properties) configuration file.
2. Update the credentials `db.url`, `db.user`, and `db.password` as needed.
3. Alternatively, you can override these values using environment variables:
   - `DB_URL`
   - `DB_USER`
   - `DB_PASSWORD`

### 2. Seeding Default Users
When the application starts, it checks if the database is empty of users. If so, it automatically seeds:
- **Admin**: Username `admin` | Password `admin123`
- **Librarian**: Username `librarian` | Password `lib123`

Passwords are secure, utilizing salted SHA-256 digests.

### 3. Compilation & Build
To compile the codebase:
```bash
mvn clean compile
```

### 4. Running the Application
To launch the interactive CLI portal:
```bash
mvn exec:java
```

### 5. Running Tests
To trigger the automated integration test suite checking validation, borrowing constraints, and overdue fines:
```bash
mvn test
```
