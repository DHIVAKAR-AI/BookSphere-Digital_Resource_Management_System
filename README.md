# 📚 Librarium — Full Stack Java Library Management System

A production-ready **Full Stack Java Application** for comprehensive library management, built with **Spring Boot 3**, **Spring Data JPA**, **H2 Database**, **SpringDoc OpenAPI (Swagger UI)**, and a responsive **modern web frontend**.

---

## 🌟 Highlights & Features

- **Full-Stack Architecture**: Clean separation of concerns with layered architecture (Controllers, Services, Repositories, Entities, DTOs, and Exception Handling).
- **Interactive REST APIs**: Fully documented RESTful endpoints with interactive Swagger UI (`/swagger-ui.html`).
- **Relational Persistence**: In-memory and persistent H2 database with relational integrity, cascading rules, and web console (`/h2-console`).
- **Complete Library Workflows**:
  - **Catalog Management**: Add, view, filter, search, and delete books.
  - **Book Circulation**: Issue books to students with validation, return books with condition tracking, and log incidents.
  - **Maintenance**: Mark copies as damaged, lost, or stolen with automatic inventory adjustments.
  - **Audit & Circulation Log**: Full historical timeline for every book transaction.
  - **Live Dashboard**: Real-time counters for unique titles, available copies, active loans, and damaged stock.
- **Modern Responsive UI**: Warm aesthetic, typography (Playfair Display & DM Sans), real-time search, modal overlays, and toast feedback.

---

## 🏗️ Technology Stack

| Component | Technology | Version / Details |
|---|---|---|
| **Backend Framework** | Spring Boot | 3.2.5 |
| **Language** | Java (JDK) | 17+ (Compatible with Java 17, 21, and 26) |
| **ORM / Data Access** | Spring Data JPA / Hibernate | 6.x |
| **Database** | H2 Database Engine | In-Memory with Web Console |
| **Validation** | Jakarta Bean Validation | Hibernate Validator |
| **API Documentation** | SpringDoc OpenAPI / Swagger UI | 2.5.0 |
| **Frontend** | HTML5, Modern CSS3, JavaScript (ES6+ Fetch API) | Served directly from Spring Boot static resources |
| **Build Tool** | Apache Maven & Maven Wrapper (`mvnw`) | 3.9+ |

---

## 📁 Project Directory Structure

```
Library_Management_System/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties     # Maven wrapper configuration
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── librarium/
│   │   │           ├── LibraryManagementApplication.java  # Main Spring Boot Entrypoint
│   │   │           ├── config/
│   │   │           │   ├── CorsConfig.java                # CORS policies
│   │   │           │   ├── DataInitializer.java           # Catalog database seeder
│   │   │           │   └── OpenApiConfig.java             # Swagger UI metadata
│   │   │           ├── controller/
│   │   │           │   ├── BookController.java            # /api/books endpoints
│   │   │           │   ├── CirculationController.java     # /api/circulation endpoints
│   │   │           │   └── DashboardController.java       # /api/dashboard endpoints
│   │   │           ├── dto/
│   │   │           │   ├── BookRequestDTO.java
│   │   │           │   ├── BookResponseDTO.java
│   │   │           │   ├── CirculationLogDTO.java
│   │   │           │   ├── DamageRequestDTO.java
│   │   │           │   ├── DashboardStatsDTO.java
│   │   │           │   ├── ErrorResponseDTO.java
│   │   │           │   ├── IssueRequestDTO.java
│   │   │           │   └── ReturnRequestDTO.java
│   │   │           ├── entity/
│   │   │           │   ├── Book.java                      # JPA Entity for books
│   │   │           │   ├── CirculationLog.java            # JPA Entity for transactions
│   │   │           │   └── CirculationType.java           # ISSUED, RETURNED, DAMAGED
│   │   │           ├── exception/
│   │   │           │   ├── BadRequestException.java
│   │   │           │   ├── GlobalExceptionHandler.java    # @RestControllerAdvice
│   │   │           │   ├── InsufficientCopiesException.java
│   │   │           │   └── ResourceNotFoundException.java
│   │   │           ├── repository/
│   │   │           │   ├── BookRepository.java            # Spring Data JPA queries
│   │   │           │   └── CirculationLogRepository.java  # Circulation log queries
│   │   │           └── service/
│   │   │               ├── BookService.java
│   │   │               ├── CirculationService.java
│   │   │               ├── DashboardService.java
│   │   │               └── impl/                          # Transactional business logic
│   │   └── resources/
│   │       ├── application.properties                     # App & DB configuration
│   │       └── static/
│   │           ├── css/
│   │           │   └── styles.css                         # UI styling & design system
│   │           ├── js/
│   │           │   ├── api.js                             # Async REST API client
│   │           │   └── app.js                             # Frontend view controller
│   │           └── index.html                             # Single-page web application
│   └── test/
│       └── java/
│           └── com/
│               └── librarium/
│                   ├── LibraryManagementApplicationTests.java
│                   └── service/
│                       └── BookServiceTest.java           # Unit & Mockito tests
├── library-management1.html                               # Original HTML prototype
├── mvnw                                                   # Maven wrapper script (Unix)
├── mvnw.cmd                                               # Maven wrapper script (Windows)
├── pom.xml                                                # Maven build dependencies
└── README.md                                              # Documentation
```

---

## 🚀 Getting Started & Running the Project

### Prerequisites
- **Java Development Kit (JDK)**: JDK 17 or later installed.
  Verify with:
  ```bash
  java -version
  ```

### Option 1: Running with Maven Wrapper (Recommended)

No manual Maven installation required:

**On Windows (PowerShell or Command Prompt):**
```powershell
.\mvnw.cmd spring-boot:run
```

**On Linux / macOS:**
```bash
./mvnw spring-boot:run
```

### Option 2: Running with Installed Maven

If Maven is installed globally on your machine:
```bash
mvn clean spring-boot:run
```

### Option 3: Running in an IDE (IntelliJ IDEA / VS Code / Eclipse)

1. Open the project folder in your IDE as a Maven project.
2. Locate `src/main/java/com/librarium/LibraryManagementApplication.java`.
3. Right-click and select **Run 'LibraryManagementApplication.main()'**.

---

## 🌐 Accessing the Application

Once the application starts (default port `8080`):

| Page | URL | Purpose |
|---|---|---|
| **Web Application** | [http://localhost:8080/](http://localhost:8080/) | Complete Full Stack Library Management Dashboard |
| **Login / Sign Up** | [http://localhost:8080/login.html](http://localhost:8080/login.html) | User Authentication & Registration Portal |
| **Swagger UI** | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) | Interactive API exploration and documentation |
| **OpenAPI Docs (JSON)** | [http://localhost:8080/api-docs](http://localhost:8080/api-docs) | Raw OpenAPI v3 specification |
| **H2 Database Console** | [http://localhost:8080/h2-console](http://localhost:8080/h2-console) | Database viewer (`JDBC URL: jdbc:h2:mem:librarydb`, User: `sa`, Password: *(empty)*) |

---

## 📡 REST API Reference

### 📖 Books API (`/api/books`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/books` | Get all books (supports query params: `search`, `status`) |
| `GET` | `/api/books/{id}` | Get book details including complete circulation history |
| `POST` | `/api/books` | Add a new book (auto-generates ID if omitted) |
| `DELETE` | `/api/books/{id}` | Delete book (safeguarded: prevented if copies are issued) |
| `GET` | `/api/books/search?query=...` | Fast multi-field search across title, author, genre, or ID |

### 🔄 Circulation API (`/api/circulation`)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/circulation/issue` | Issue a book to a student (decrements available copies) |
| `POST` | `/api/circulation/return` | Return an issued book (increments available copies) |
| `POST` | `/api/circulation/damage` | Mark copies as damaged/lost with reason and notes |
| `GET` | `/api/circulation/history` | Filter circulation records by `type` or search `query` |
| `GET` | `/api/circulation/recent` | Get latest circulation activity feed |

### 📊 Dashboard API (`/api/dashboard`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/dashboard/stats` | Real-time counts: titles, available, issued, and lost |
| `GET` | `/api/dashboard/recent-activity` | Most recent circulation transactions |

### 🔐 Authentication API (`/api/auth`)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/login` | Authenticate user credentials and retrieve session token |
| `POST` | `/api/auth/signup` | Register a new user account (Student, Faculty, or Librarian) |
| `GET` | `/api/auth/me` | Fetch currently authenticated user profile |
| `POST` | `/api/auth/logout` | Terminate session and invalidate auth token |

---

## 🧪 Running Automated Tests

To run the automated unit and integration tests:
```bash
.\mvnw.cmd test
```
or
```bash
mvn test
```

Included tests:
- `LibraryManagementApplicationTests`: Verifies that Spring Boot context loads successfully.
- `BookServiceTest`: Unit tests using Mockito for book retrieval, creation, duplicate ID validation, and deletion safeguards.

---

## 📜 License

This project is licensed under the Apache License 2.0.

