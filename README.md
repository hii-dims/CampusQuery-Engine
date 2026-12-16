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

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot 3.2.4 |
| Build | Maven |
| Database | PostgreSQL |
| Vector search | pgvector |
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
    A[Student / Faculty / Admin]
    B[Web Dashboard]
    C[Spring Boot REST API]
    D[Spring Security]
    E[PDF Extraction]
    F[Text Chunking and Metadata]
    G[Ollama Embeddings]
    H[PostgreSQL + pgvector]
    I[Similarity Search]
    J[RAG Prompt Builder]
    K[Ollama Chat Model]
    L[Answer with Sources]

    A --> B --> C --> D
    D --> E --> F --> G --> H
    B --> C
    C --> I
    I --> G
    I --> H
    I --> J --> K --> L --> B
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
4. Database-level visibility rules filter accessible content.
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

```sql
CREATE DATABASE campus_query;
```

Connect to the database and enable pgvector:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

### 3. Download Ollama models

Start Ollama and run:

```bash
ollama pull nomic-embed-text
ollama pull qwen3:4b-instruct
```

Ollama should be accessible at:

`http://localhost:11434`

### 4. Configure the application

Edit:

`src/main/resources/application.properties`

Example local configuration:

```properties
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/campus_query
spring.datasource.username=dims
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.cache.type=simple

rag.chunk-size=1000
rag.chunk-overlap=200

rag.max-extracted-text-characters=5000000
rag.max-chunks-per-document=5000

spring.servlet.multipart.max-file-size=20MB
spring.servlet.multipart.max-request-size=22MB
```

Change database settings to match your local PostgreSQL installation.

**Never commit real passwords, API keys or other secrets to GitHub.** These settings are development examples, not production credentials.

### 5. Run the application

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

Run the test suite:

```bash
mvn test
```

For integration tests, use a separate test database:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/campus_query_test \
SPRING_DATASOURCE_USERNAME=dims \
SPRING_DATASOURCE_PASSWORD= \
mvn test
```

Ensure that the test database exists and has pgvector enabled.

Tests cover areas including document privacy, RAG retrieval permissions, deletion authorization, ingestion validation and admin user management.

Never run destructive tests against your main application database.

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

## Screenshots

Screenshots can be added here after capturing the running application.

Suggested screenshots:

1. Login and registration.
2. Faculty dashboard and document upload.
3. Document library.
4. RAG answers with source references.
5. Admin user management.

## Project Structure

```text
CampusQuery-Engine/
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
│   │       └── static/
│   └── test/
├── pom.xml
└── README.md
```

## Author

**Dims**

GitHub: [@hii-dims](https://github.com/hii-dims)

Repository: [CampusQuery-Engine](https://github.com/hii-dims/CampusQuery-Engine)

## License

No license has been specified yet. All rights remain with the repository owner unless a license is added.
