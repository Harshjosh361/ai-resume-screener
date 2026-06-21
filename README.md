# AI Resume Screening System

An event-driven resume screening system built with **Spring Boot**, **Apache Kafka**, and **PostgreSQL**.

## Architecture

When a resume is uploaded via REST API:
1. The resume is saved to **PostgreSQL**
2. A `ResumeUploadedEvent` is published to **Kafka**
3. Three independent consumers process the event:
   - **AI Scoring Service** — Evaluates candidate skills using a weighted scoring algorithm
   - **Email Notification Service** — Sends acknowledgement and alert notifications
   - **Analytics Service** — Updates aggregate recruitment metrics

## Tech Stack

| Technology | Purpose |
|-----------|---------|
| Spring Boot 3.2 | Application framework |
| Apache Kafka | Event streaming / message broker |
| PostgreSQL 15 | Relational database |
| Spring Data JPA | ORM / Data access |
| Lombok | Boilerplate reduction |
| Docker Compose | Infrastructure orchestration |

## Quick Start

### 1. Start Infrastructure
```bash
docker-compose up -d
```
This starts PostgreSQL, Kafka, Zookeeper, and Kafka UI.

### 2. Build & Run
```bash
./mvnw spring-boot:run
```

### 3. Upload a Resume
```bash
curl -X POST http://localhost:8080/api/resumes \
  -H "Content-Type: application/json" \
  -d '{
    "candidateName": "John Doe",
    "email": "john@example.com",
    "jobTitle": "Backend Developer",
    "skills": "Java, Spring Boot, Kafka, PostgreSQL, Docker, REST API",
    "experienceYears": 4,
    "resumeText": "Experienced backend developer with expertise in building scalable microservices using Spring Boot and Kafka. Proficient in designing REST APIs, implementing event-driven architecture, and working with distributed systems. Strong understanding of clean code principles and agile methodologies."
  }'
```

### 4. Check Results
```bash
# Get AI score
curl http://localhost:8080/api/resumes/1/score

# Get analytics
curl http://localhost:8080/api/analytics

# List all resumes
curl http://localhost:8080/api/resumes
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/resumes` | Upload a new resume |
| GET | `/api/resumes` | List all resumes |
| GET | `/api/resumes/{id}` | Get resume by ID |
| GET | `/api/resumes/{id}/score` | Get AI score |
| GET | `/api/analytics` | Get recruitment metrics |
| GET | `/api/health` | Health check |

## Kafka UI

Access the Kafka UI at `http://localhost:8090` to monitor topics, consumer groups, and messages.
