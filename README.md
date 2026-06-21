# HireStream: Event-Driven ATS

An event-driven, full-stack AI Resume Screening system designed to automate candidate evaluation using **Spring Boot**, **Apache Kafka**, **PostgreSQL**, and **React (Vite)**. 

This project demonstrates a real-world implementation of event-driven microservice patterns. When a PDF resume is uploaded, it triggers a `ResumeUploadedEvent` via Kafka, allowing multiple independent consumer services (AI Scoring, Email Notifications, Analytics) to process the resume in parallel without blocking the main thread.

---

## 🚀 Features

- **Event-Driven Architecture:** True asynchronous processing using Apache Kafka.
- **PDF Extraction:** Parses real PDF resumes utilizing Apache PDFBox.
- **AI Scoring Engine:** Evaluates candidates based on skill match (45%), experience (25%), and keyword density (30%).
- **Multi-Consumer Parallelism:** 
  - `AiScoringConsumer`: Analyzes and scores the resume.
  - `EmailNotificationConsumer`: Simulates sending candidate updates.
  - `AnalyticsConsumer`: Updates global recruitment metrics.
- **Premium Frontend:** A beautiful, responsive React SPA with dynamic routing, glassmorphism design, and PDF drag-and-drop.
- **Unified Docker Deployment:** Compiles and bundles the React frontend inside the Spring Boot JAR, deploying the entire full-stack application (along with Postgres and Kafka) in a single container network.

---

## 🛠️ Technology Stack

- **Backend:** Java 17, Spring Boot 3.2.5, Spring Data JPA, Spring Kafka
- **Frontend:** React 18, Vite, React Router, Lucide Icons, Vanilla CSS
- **Database:** PostgreSQL 15
- **Message Broker:** Apache Kafka & Zookeeper
- **Infrastructure:** Docker & Docker Compose

---

## 🏃‍♂️ How to Run Locally (Docker)

The absolute easiest way to run the entire project is using Docker. You do not need Java, Node.js, or PostgreSQL installed on your machine—just Docker!

### Prerequisites
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) installed and running.

### Quick Start
1. Clone the repository:
   ```bash
   git clone https://github.com/Harshjosh361/ai-resume-screener.git
   cd ai-resume-screener
   ```

2. Spin up the entire stack:
   ```bash
   docker compose up -d --build
   ```
   *(Note: The first time you run this, it may take 2-5 minutes as it downloads Java/Node images and compiles the backend and frontend).*

3. **Access the Application:**
   - **Main Web Interface:** [http://localhost:8080/](http://localhost:8080/)
   - **Kafka Control Panel:** [http://localhost:8090/](http://localhost:8090/)

---

## 💻 How to Run Locally (For Developers)

If you want to edit code and see hot-reloading, you should run the backend and frontend separately.

### 1. Start Infrastructure (DB & Kafka)
```bash
docker compose up -d postgres zookeeper kafka kafka-ui
```

### 2. Start the Spring Boot Backend
Ensure you have JDK 17 installed.
```bash
./mvnw spring-boot:run
```

### 3. Start the React Frontend
Ensure you have Node.js 18+ installed.
```bash
cd frontend
npm install
npm run dev
```
Access the frontend at `http://localhost:3000/`.

---

## 📡 API Endpoints

The backend provides a full REST API.

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/resumes/upload` | Upload a PDF resume (multipart/form-data) |
| POST | `/api/resumes` | Upload a resume via JSON |
| GET | `/api/resumes` | List all processed resumes |
| GET | `/api/resumes/{id}` | Get specific resume details |
| GET | `/api/resumes/{id}/score` | Get AI scoring breakdown |
| GET | `/api/analytics` | Get global recruitment metrics |
| GET | `/api/health` | Service health check |

---

## 🏗️ Architecture Flow

1. User submits a PDF resume and metadata via the React UI.
2. Spring Boot `PdfParserService` extracts raw text from the PDF.
3. The `ResumeController` saves the initial raw record to PostgreSQL.
4. A `ResumeUploadedEvent` is published to the `resume-events` Kafka Topic.
5. Kafka immediately notifies the 3 independent consumer groups.
6. The AI Consumer processes the text, generates a score, and updates the database.
7. The user views the real-time calculated results on the React Dashboard.
