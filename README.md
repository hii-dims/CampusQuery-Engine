# CampusQuery Engine

**An AI-powered university knowledge assistant built with Spring Boot, PostgreSQL, pgvector, and Ollama.**

CampusQuery Engine is a Retrieval-Augmented Generation (RAG) application that helps students and faculty search academic documents and receive context-grounded answers with source references.

## Demo Video

[▶ Watch the CampusQuery Engine Demo](demo/CampusQuery-Showcase.mp4)

A short walkthrough of the login, student workspace, document library, faculty tools, and admin dashboard.

## Features

- **AI-powered academic Q&A** using Retrieval-Augmented Generation.
- **Semantic document search** using PostgreSQL and pgvector.
- **PDF processing** with Apache PDFBox.
- **Source references** included with generated answers.
- **Role-based access** for Students, Faculty, and Admins.
- **Document visibility controls**: PRIVATE, CAMPUS, and RESTRICTED.
- **Admin dashboard** for user management.
- **Local AI inference** using Ollama.

## Screenshots

### Login
![Login Page](screenshots/login.png)

### Student Dashboard
![Student Dashboard](screenshots/student-dashboard.png)

### Document Library
![Document Library](screenshots/document-library.png)

### Faculty Upload
![Faculty Upload](screenshots/faculty-upload.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard-1.png)

### Admin Dashboard — Details
![Admin Dashboard Details](screenshots/admin-dashboard-2.png)

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot 3.2.4 |
| Build Tool | Maven |
| Database | PostgreSQL |
| Vector Search | pgvector |
| AI Runtime | Ollama |
| Embedding Model | `nomic-embed-text` |
| Chat Model | `qwen3:4b-instruct` |
| PDF Processing | Apache PDFBox |
| Security | Spring Security, BCrypt |
| Frontend | HTML, CSS, JavaScript |

AI inference runs locally through Ollama. No paid OpenAI API key is required.

## Document Access

| Visibility | Access |
|---|---|
| PRIVATE | Uploader and Admin |
| CAMPUS | All authenticated users |
| RESTRICTED | Admin only |

**Roles:**
- Student: Ask academic questions and access campus documents.
- Faculty: Ask questions and upload academic documents.
- Admin: Manage users and documents.

## Getting Started

### Prerequisites

- Java 17
- Maven 3.9 or compatible
- PostgreSQL with pgvector
- Ollama

### 1. Clone the repository

```bash
git clone https://github.com/hii-dims/CampusQuery-Engine.git
cd CampusQuery-Engine
```

### 2. Set up PostgreSQL

Create the application database:

```sql
CREATE DATABASE campus_query;
```

Connect to the database and enable pgvector:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Ensure the database schema is initialized using the project's supported schema setup before running the application.

### 3. Set up Ollama

Install and start Ollama, then download the required models:

```bash
ollama pull nomic-embed-text
ollama pull qwen3:4b-instruct
```

Ollama should be accessible at `http://localhost:11434`.

### 4. Configure the application

Update the database settings in:

`src/main/resources/application.properties`

The application supports environment variables for database and Ollama configuration.

**Important:** Flyway migrations are disabled by default, and Hibernate uses schema validation. Review the database schema before changing migration settings. Never commit real credentials or secrets.

### 5. Run the application

```bash
mvn spring-boot:run
```

Open:

`http://localhost:8080`

### API Documentation

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

OpenAPI specification:

`http://localhost:8080/v3/api-docs`

## Testing

The project includes tests for document access, RAG permissions, document ingestion, and admin functionality.

Run tests using a separate test database, not the main application database.

## Project Structure

```text
CampusQuery-Engine/
├── demo/
│   └── CampusQuery-Showcase.mp4
├── screenshots/
├── src/
│   ├── main/
│   │   ├── java/com/university/knowledge/
│   │   └── resources/
│   └── test/
├── pom.xml
└── README.md
```


GitHub: [@hii-dims](https://github.com/hii-dims)

Repository: [CampusQuery-Engine](https://github.com/hii-dims/CampusQuery-Engine)
