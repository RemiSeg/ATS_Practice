# CV Matcher Backend

## Overview
Spring Boot backend POC for CV-to-job AI matching with reviewer workflow.

## Tech Stack
Java 17, Spring Boot, Spring Web, Spring Data JPA, Spring Security, Flyway, PostgreSQL, PDFBox, OpenAI API, Maven.

## Environment Variables
- DB_USERNAME
- DB_PASSWORD
- OPENAI_API_KEY
- OPENAI_MODEL

## PostgreSQL Setup
```sql
CREATE DATABASE cv_matcher;
```

## Run
```bash
mvn spring-boot:run
```

## Test
```bash
mvn test
```

## API
- POST /api/auth/register
- POST /api/auth/login
- POST /api/cvs/upload
- GET /api/cvs/user/{userId}
- GET /api/cvs/{id}
- POST /api/jobs
- GET /api/jobs
- GET /api/jobs/{id}
- GET /api/jobs/user/{userId}
- POST /api/matches
- GET /api/matches
- GET /api/matches/{id}
- GET /api/matches/user/{userId}
- GET /api/reviewer/{reviewerId}/reports
- GET /api/reviewer/{reviewerId}/reports/{reportId}
- POST /api/reviewer/reports/{reportId}/feedback

## Manual Smoke Test Order
1. Register USER
2. Register REVIEWER
3. Upload PDF CV
4. Create job description
5. Run match
6. Fetch match report
7. Submit reviewer feedback
