# Patient Appointment Workshop

A teaching monorepo for a 2.5-hour college workshop: **From Idea to Production: building a patient appointment scheduling app**.

## Tech stack

- Backend: Java 21, Spring Boot 4.1.0, Spring Web, Spring Data JPA, Validation, H2, springdoc OpenAPI
- Frontend: React + Vite
- Packaging: Docker and Docker Compose

## Workshop checkpoints

The repository is prepared as a Git story. Use these checkpoints during the workshop:

```bash
git log --oneline --decorate --all
git checkout checkpoint/00-problem-story
git checkout checkpoint/01-backend-domain
git checkout checkpoint/02-rest-api
git checkout checkpoint/03-openapi-and-errors
git checkout checkpoint/04-react-ui
git checkout checkpoint/05-docker-ready
```

## Run backend locally

```bash
cd backend
./mvnw spring-boot:run
```

If you do not use the included Maven wrapper, run:

```bash
mvn spring-boot:run
```

Open:

- API: http://localhost:8080/api/doctors
- H2 console: http://localhost:8080/h2-console
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Swagger UI: http://localhost:8080/swagger-ui.html

## Run frontend locally

```bash
cd frontend
npm install
npm run dev
```

Open: http://localhost:5173

## Build backend

```bash
cd backend
./mvnw clean package
java -jar target/appointment-api-0.0.1-SNAPSHOT.jar
```

## Build Docker images and run everything

From the repo root:

```bash
docker compose up --build
```

Open the app at: http://localhost:5173

## Useful API calls

```bash
curl http://localhost:8080/api/doctors
curl "http://localhost:8080/api/doctors/1/slots?date=2026-08-20"

curl -X POST http://localhost:8080/api/appointments \
  -H "Content-Type: application/json" \
  -d '{"patientName":"Rahul Sharma","patientEmail":"rahul@example.com","doctorId":1,"slotId":1}'

curl http://localhost:8080/api/doctors/1/appointments

curl -X PATCH http://localhost:8080/api/appointments/1/status \
  -H "Content-Type: application/json" \
  -d '{"status":"COMPLETED"}'
```

## Teaching goal

The goal is not to teach every line of React or Spring Boot. The goal is to show how one requirement becomes:

```text
Requirement -> user story -> API contract -> backend -> frontend -> tests -> Docker -> production conversation
```
