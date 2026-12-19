# CampusQuery Engine

**An AI-powered university knowledge assistant built with Spring Boot, PostgreSQL, pgvector and local Ollama models.**

CampusQuery Engine is a Retrieval-Augmented Generation (RAG) application that helps students and faculty search university academic documents and receive context-grounded answers with source references.

## Features

- **AI-powered academic search:** Semantic search and RAG-based question answering.
- **PDF ingestion:** Extracts, chunks and indexes academic PDFs using Apache PDFBox.
- **Academic metadata:** Supports course codes, semesters and departments.
- **Vector search:** PostgreSQL with pgvector.
- **Local AI inference:** Ollama models for embeddings and chat.
- **Source references:** Answers include document titles and chunk indexes.
- **Document privacy:** PRIVATE, CAMPUS and RESTRICTED visibility.
- **Authentication:** Session-based login and BCrypt password hashing.
- **Role-based access:** STUDENT, FACULTY and ADMIN.
- **Admin dashboard:** Registered user management.
- **Embedding caching:** Spring Cache reduces repeated embedding requests.
- **Input safeguards:** Configurable upload, extracted-text and chunk limits.
- **Database migrations:** Versioned Flyway migrations, disabled by default.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot 3.2.4 |
| Build | Maven |
| Database | PostgreSQL |
| Vector search | pgvector |
| Database migrations | Flyway |
| PDF processing | Apache PDFBox |
| Embedding model | Ollama `nomic-embed-text` |
| Chat model | Ollama `qwen3:4b-instruct` |
| Embedding dimensions | 768 |
| Security | Spring Security, BCrypt |
| ORM | Spring Data JPA / Hibernate |
| Caching | Spring Cache |
| API documentation | Springdoc OpenAPI |
| Frontend | HTML, CSS, JavaScript |

AI inference runs locally through Ollama. No paid OpenAI API key is required.

## Architecture

```mermaid
flowchart TD
    A[Student / Faculty / Admin] --> B[Web Dashboard]
    B --> C[Spring Boot REST API]
    C --> D[Spring Security]
    D --> E[PDF Extraction]
    E --> F[Text Chunking and Metadata]
    F --> G[Ollama Embeddings]
    G --> H[PostgreSQL + pgvector]
    C --> I[Similarity Search]
    I --> H
    I --> J[RAG Prompt Builder]
    J --> K[Ollama Chat Model]
    K --> L[Answer with Sources]
    L --> B
```

### Document ingestion

1. Faculty or Admin uploads an academic PDF.
2. Apache PDFBox extracts the text.
3. The application splits the text into overlapping chunks.
4. Academic metadata is associated with the document.
5. Ollama generates 768-dimensional embeddings.
6. Chunks and embeddings are stored in PostgreSQL with pgvector.

### Question answering

1. An authenticated user submits a question.
2. Ollama generates a question embedding.
3. pgvector retrieves relevant document chunks.
4. Document visibility rules filter accessible content.
5. The retrieved context is sent to the local chat model.
6. The application returns an answer with source references.

## Document Visibility

| Visibility | Access |
|---|---|
| PRIVATE | Uploader and Admin |
| CAMPUS | All authenticated users |
| RESTRICTED | Admin only |

### Role permissions

| Capability | Student | Faculty | Admin |
|---|---:|---:|---:|
| Ask questions | Yes | Yes | Yes |
| View CAMPUS documents | Yes | Yes | Yes |
| Upload documents | No | Yes | Yes |
| View own PRIVATE documents | No | Yes | Yes |
| View all PRIVATE documents | No | No | Yes |
| View RESTRICTED documents | No | No | Yes |
| Delete own documents | No | Yes | Yes |
| Delete others' documents | No | No | Yes |
| Manage users | No | No | Yes |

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

### 2. Create the PostgreSQL database

Create a dedicated application database:

```sql
CREATE DATABASE campus_query;
```

Connect to `campus_query` and enable pgvector:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

The application uses Hibernate schema validation by default. Ensure the database schema has been initialized using the project's supported schema setup before starting the application.

**Important:** Flyway is disabled by default. Do not enable migrations against an existing database until its schema has been inspected and a backup has been secured.

### 3. Download Ollama models

Install and start Ollama, then run:

```bash
ollama pull nomic-embed-text
ollama pull qwen3:4b-instruct
```

Ollama should be accessible at:

`http://localhost:11434`

### 4. Configure the application

The default local configuration is in:

`src/main/resources/application.properties`

The application supports environment-variable overrides:

| Variable | Default |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `5432` |
| `DB_NAME` | `campus_query` |
| `DB_USERNAME` | `dims` |
| `DB_PASSWORD` | Empty |
| `PORT` | `8080` |
| `OLLAMA_BASE_URL` | `http://localhost:11434` |
| `OLLAMA_EMBEDDING_MODEL` | `nomic-embed-text` |
| `OLLAMA_CHAT_MODEL` | `qwen3:4b-instruct` |
| `DDL_AUTO` | `validate` |
| `SHOW_SQL` | `false` |
| `FLYWAY_ENABLED` | `false` |
| `FLYWAY_BASELINE_ON_MIGRATE` | `false` |

The application defaults to:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.flyway.enabled=false
spring.flyway.baseline-on-migrate=false
```

These settings avoid automatic Hibernate schema modification, unnecessary SQL logging and automatic Flyway migrations.

Change database settings to match your local PostgreSQL installation.

**Never commit real passwords, API keys or other secrets to GitHub.**

### 5. Run the application

From the project directory:

```bash
mvn spring-boot:run
```

Open:

`http://localhost:8080`

### 6. API documentation

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

OpenAPI JSON:

`http://localhost:8080/v3/api-docs`

## API Reference

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/auth/register` | Register Student | Public |
| POST | `/api/auth/login` | Login | Public |
| POST | `/api/auth/logout` | Logout | Authenticated |
| GET | `/api/auth/me` | Current user | Authenticated |
| GET | `/api/auth/csrf` | CSRF token information | Public |
| GET | `/api/health` | Application health response | Public |
| GET | `/api/documents` | List accessible documents | Authenticated |
| POST | `/api/documents/upload` | Upload PDF | Faculty / Admin |
| DELETE | `/api/admin/documents/{id}` | Delete document | Faculty / Admin, ownership enforced |
| GET | `/api/admin/users` | List registered users | Admin |
| POST | `/api/rag/ask` | Ask an academic question | Authenticated |

Session authentication and CSRF protection apply to relevant requests.

## Testing

The test suite uses a separate database. Do not run integration tests against your main application database.

Create the test database if it does not already exist:

```sql
CREATE DATABASE campus_query_test;
```

Connect to `campus_query_test` and enable pgvector:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Run the tests using the separate database configuration:

```bash
DB_HOST=localhost \
DB_PORT=5432 \
DB_NAME=campus_query_test \
DB_USERNAME=dims \
DB_PASSWORD= \
FLYWAY_ENABLED=false \
mvn test
```

Use the appropriate database username and password for your local PostgreSQL installation.

Tests cover areas including document privacy, RAG retrieval permissions, deletion authorization, ingestion validation and admin user management.

**Never run destructive tests against your main application database.**

## Security and Production Notes

The project is configured primarily for local development.

Before production deployment:

- Store credentials in environment variables or a secrets manager.
- Use HTTPS.
- Secure database access.
- Configure production session-cookie settings.
- Use managed database migrations.
- Review upload limits and resource usage.
- Configure backups and monitoring.
- Review account provisioning and administrative procedures.

The current health endpoint reports application availability; it does not independently verify PostgreSQL or Ollama health.

## Docker Notes

The included Docker Compose configuration references an existing external PostgreSQL volume. It is not a clean, standalone database setup for a fresh installation.

Do not run Docker Compose as a fresh setup without first reviewing the volume and container configuration. Preserve existing database volumes and backups.

## Screenshots

### Login Page

![Login Page](screenshots/login.png)

### Student Dashboard

![Student Dashboard](screenshots/student-dashboard.png)

### Document Library

![Document Library](screenshots/document-library.png)

### Faculty Document Upload

![Faculty Upload](screenshots/faculty-upload.png)

### Admin Dashboard - Overview

![Admin Dashboard Overview](screenshots/admin-dashboard-1.png)

### Admin Dashboard - Details

![Admin Dashboard Details](screenshots/admin-dashboard-2.png)

## Project Structure

```text
CampusQuery-Engine/
├── screenshots/
│   ├── login.png
│   ├── student-dashboard.png
│   ├── document-library.png
│   ├── faculty-upload.png
│   ├── admin-dashboard-1.png
│   └── admin-dashboard-2.png
├── src/
│   ├── main/
│   │   ├── java/com/university/knowledge/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── db/
│   │       │   └── migration/
│   │       └── static/
│   └── test/
├── pom.xml
└── README.md
```

## Author

**Dims**

GitHub: [@hii-dims](https://github.com/hii-dims)

Repository: [CampusQuery-Engine](https://github.com/hii-dims/CampusQuery-Engine)

## Flyway Database Migrations

Versioned SQL migrations are stored in:

`src/main/resources/db/migration/`

Flyway is disabled by default:

- `spring.flyway.enabled=false`
- `spring.flyway.baseline-on-migrate=false`
- `spring.jpa.hibernate.ddl-auto=validate`

To explicitly enable migrations against the separate test database:

```bash
FLYWAY_ENABLED=true \
FLYWAY_BASELINE_ON_MIGRATE=true \
DB_HOST=localhost \
DB_PORT=5432 \
DB_NAME=campus_query_test \
DB_USERNAME=dims \
DB_PASSWORD= \
mvn spring-boot:run
```

The baseline option should only be enabled after inspecting an existing database and confirming its schema matches the expected baseline.

Back up important databases before planning migrations. Never experiment with migrations against a database containing important data.

**Important:** The migration command above is intended for the separate test database. Do not point it at your main `campus_query` database or existing Docker database without a reviewed migration plan and verified backup.