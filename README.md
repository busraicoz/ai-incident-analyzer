
#  AI Incident Analysis API

This project provides a production-ready reference architecture for building an AI-powered incident analysis API. It's designed to demonstrate how to integrate Generative AI (Google Gemini) into a backend system in a way that is both powerful and pragmatic, using Spring Boot and Elasticsearch.

---

---

## Architecture Overview

The system is designed as a standard microservice architecture with a clear separation of concerns.

```
+-------------------+      +-------------------------+      +---------------------+
|   Log Sources     |----->|  AI Incident Analyzer   |----->|   Google Vertex AI  |
| (Other Services)  |      |      (Spring Boot)      |      |      (Gemini)       |
+-------------------+      +-------------------------+      +---------------------+
                             |        |         ^
                             |        |         |
                             |        v         |
                             |  +-----------------+
                             |  |  Elasticsearch  |
                             |  +-----------------+
                             |
                             v
                       +-----------+
                       | logs.json |
                       +-----------+
```

**Data Flow:**

1.  **Log Ingestion:** The `MockLogService` simulates other microservices generating logs, which are stored in Elasticsearch.
2.  **API Trigger:** A user calls the `POST /api/incidents/analyze` endpoint.
3.  **Spike Detection & Retrieval:** The `LogRetrievalService` queries Elasticsearch to find a recent spike of `ERROR` level logs within a specific time window.
4.  **AI-Powered Analysis:** If a critical mass of errors is found, the `IncidentService` sends the curated logs to Google's Gemini model via the Vertex AI API.
5.  **Structured Response:** The AI returns a structured JSON analysis, which is then formatted into a final `IncidentReport` and sent back to the user.

---

## 🛠️ Technology Stack

| Component             | Technology        | Purpose                                                              |
| --------------------- | ----------------- | -------------------------------------------------------------------- |
| **Application Core**  | Spring Boot 3.x   | Robust, convention-over-configuration framework for building the API |
| **Data Persistence**  | Elasticsearch     | Storing, indexing, and fast retrieval of log data                    |
| **AI Model**          | Google Gemini     | Root Cause Analysis (RCA) and incident summarization               |
| **Containerization**  | Docker            | Packaging the application and its dependencies                       |
| **Orchestration**     | Docker Compose    | Running the multi-container local environment (App + Elasticsearch)  |
| **Build Tool**        | Maven             | Dependency management and project build                              |
| **Language**          | Java 21           | The underlying programming language                                  |

---

## Setup and Deployment

### Prerequisites

-   **Java 21+**: Ensure your `JAVA_HOME` is set correctly.
-   **Maven 3.8+**: For building the project.
-   **Docker & Docker Compose**: For running the local environment.
-   **Google Cloud CLI (`gcloud`)**: For authenticating with Vertex AI.

### 1. Configure Google Cloud Authentication

You only need to do this once. This command logs you in and saves your credentials where the application can find them.

```bash
# Log in with your Google account
gcloud auth application-default login

# Set your active GCP project
gcloud config set project <YOUR_GCP_PROJECT_ID>

# Enable the Vertex AI Platform API for the project
gcloud services enable aiplatform.googleapis.com
```

### 2. Build and Run the Application

This single command will build the application, create the Docker images, and start the entire stack.

```bash
mvn clean package -DskipTests

docker-compose up --build
```

The services will be available at:
-   **Application API**: `http://localhost:8081`
-   **Elasticsearch**: `http://localhost:9200`
-   **Kibana (Optional)**: `http://localhost:5601`

---

## API Endpoints

### Analyze Incidents

Triggers the full analysis pipeline: retrieves error logs, calls the AI model, and returns a structured report.

**Endpoint:** `POST /api/incidents/analyze`

**Example Request:**
```bash
curl -X POST http://localhost:8081/api/incidents/analyze
```

**Example Response:**
```json
{
  "summary": {
    "totalIncidents": 8,
    "analysisTimestamp": "2026-04-21 14:30:00"
  },
  "incidents": [
    {
      "service": "db-service",
      "timestamp": "2026-04-21 14:29:55",
      "message": "Connection pool exhausted. Timeout waiting for idle connection...",
      "rootCause": "The database connection pool is exhausted, likely due to a surge in requests or connections not being closed properly.",
      "remediation": "Increase the max connection pool size. Investigate services for connection leaks."
    },
    {
      "service": "order-service",
      "timestamp": "2026-04-21 14:29:57",
      "message": "Failed to persist transaction. Database unreachable or timing out.",
      "rootCause": "This is a downstream effect of the database connection pool exhaustion.",
      "remediation": "No action needed on this service. Resolving the database issue will fix this."
    }
  ]
}
```