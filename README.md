# Student Grade Management API

## Description

I built this Spring Boot API to let teachers record assessment grades for individual students. Before saving a grade in MongoDB, the API checks that the teacher is employed and assigned to the course, and that the student is currently enrolled in that course.

---

## Architecture

The application follows a layered architecture to separate HTTP
request handling, business logic, and database operations.

| Layer             | Responsibility                                                         |
|-------------------|------------------------------------------------------------------------|
| Controller        | Handles HTTP requests and responses                                    |
| Service           | Enforces business rules and coordinates operations                     |
| Repository        | Provides MongoDB data access                                           |
| Mapper            | Converts request objects into assessment records and builds responses  |
| Exception Handler | Centralizes application error handling                                 |

Request and response DTOs separate the external API contract from database models.

---

## Local Development Setup

### Prerequisites
- JDK 25
- MongoDB
- MongoDB Database Tools (**mongoimport**)

### Run Locally

Run the following commands from the repository root with
MongoDB running locally.

>These commands populate a local development database and
>replace existing records with matching institution IDs.

```sh
cd grade-management

export dbUrl='mongodb://localhost:27017/grade_management_demo'

mongoimport --uri="$dbUrl" \
  --collection=teachers \
  --file=seed/teachers.json \
  --jsonArray \
  --mode=upsert \
  --upsertFields=institutionId

mongoimport --uri="$dbUrl" \
  --collection=students \
  --file=seed/students.json \
  --jsonArray \
  --mode=upsert \
  --upsertFields=institutionId

./mvnw spring-boot:run
```

## Test Scenarios

The [seed files](grade-management/seed/) contain four students and four
teachers, including inactive records for testing business rule violations.

After importing both collections, use the following scenarios to verify the API's behavior.


| Teacher | Student | Course  | Expected Status | Scenario                       |
|---------|---------|---------|-----------------|--------------------------------| 
| T001    | S001    | CS101   | 🟢 201          | Valid Grade Submission         |
| T002    | S003    | MATH201 | 🟢 201          | Valid Grade Submission         |
| T003    | S002    | ENG202  | 🟢 201          | Valid Grade Submission         |
| T004    | S001    | CS101   | 🔴 403          | Teacher no longer employed     |
| T001    | S001    | MATH201 | 🔴 403          | Teacher not assigned to course |
| T001    | S004    | CS101   | 🔴 422          | Student no longer enrolled     |
| T001    | S003    | CS101   | 🔴 422          | Student not taking course      |
| T999    | S001    | CS101   | 🔴 404          | Teacher does not exist         |
| T001    | S999    | CS101   | 🔴 404          | Student does not exist         |


---

## Post a Grade

In a second terminal, submit a quiz grade of 92.5 for student `S001`.

```sh
curl -i http://localhost:8080/v1/grade-management/grades \
  -H 'Content-Type: application/json' \
  -d '{
    "teacherId": "T001",
    "studentId": "S001",
    "courseId": "CS101",
    "assessmentType": "QUIZ",
    "assessmentId": "Q1",
    "grade": 92.5
  }'
```

All six fields are required. The grade must be between 0 and 100 inclusive. Supported assessment types are `HOMEWORK`, `QUIZ`, `MIDTERM`, `FINAL`, and `EXAM`.

A successful request returns **201 Created** with a generated four-digit transaction ID.

```json
{ "transactionId": "0427" }
```

To try a rejection, change only `courseId` to `MATH201`. The example teacher isn't assigned to that course, so the API returns **403 Forbidden** before saving the grade.

| HTTP status               | Reason                                                                 |
|---------------------------|------------------------------------------------------------------------|
| 400 Bad Request           | A required field is missing or the grade is outside the allowed range. |
| 403 Forbidden             | The teacher is no longer employed or isn't assigned to the course.     |
| 404 Not Found             | The teacher or student ID doesn't match a record.                      |
| 422 Unprocessable Content | The student is no longer enrolled or isn't taking the course.          |
| 500 Internal Server Error | A database operation failed or an unexpected error occurred.           |

## Run the Tests

From `grade-management/`, run `./mvnw test`. The controller test uses MockMvc to verify a successful grade submission, including the HTTP response status and response body. Service tests use Mockito to verify business rules and database failure handling without requiring a running MongoDB instance.

---
## Future Improvements 

### Grade Retrieval

I would extend the API to support retrieving a student's 
grades for a specific course by adding the following 
endpoint.

>**GET /v1/students/{studentId}/courses/{courseId}/grades**

Students would be restricted to viewing their own grades. 
Teachers would be restricted to students enrolled in courses they teach. 
I would also introduce pagination and filtering by assessment type.

### Authentication and Authorization

The current implementation validates teacher employment and 
course assignments using the teacher ID supplied in the request. 
It does not authenticate the caller.

I would integrate Spring Security with **JWT-based authentication** 
and derive the teacher's identity from the authenticated principal. 
I would enforce authorization through role and course assignment checks.

### Testing

I would expand the existing test suite by adding integration 
tests against a containerized MongoDB instance using Testcontainers.

Additional coverage would include:
- Database persistence and retrieval 
- Invalid request payloads
- Database connectivity failures
- Duplicate grade submissions
- Concurrent grade submissions
- Boundary values for grade validation

### Scalability and Reliability 

The current implementation generates four-digit transaction IDs, 
which limits the number of unique identifiers and introduces the 
possibility of collisions. 

I would replace these identifiers with UUIDs and introduce idempotency 
keys to prevent duplicate grade submissions caused by client retries.

---

## Q&A

**How did you use AI?**

I made the architecture decisions and wrote the application code. I used AI to review my code for maintainability and accuracy.

**Why MongoDB?**

My professional experience has primarily involved Microsoft SQL Server. I chose 
MongoDB for this project to expand my experience with document-oriented databases 
and explore the differences between relational and document-based data modeling.

MongoDB allows each assessment submission to be represented as an independent document. 
I also implemented a compound index on student ID and course ID to support 
anticipated grade retrieval queries.

A relational database would also be a reasonable choice for this application, 
particularly given the relationships between teachers, students, courses, 
and assessments.

**What data model did you use?** 

I implemented an append-only approach for assessment submissions. Each 
successful request creates a new assessment document and preserves 
previous submissions.

I chose this approach to explore historical recordkeeping and auditability, 
concepts that are particularly relevant to financial applications.

One trade-off is that determining the current grade becomes more 
complex when multiple submissions exist for the same assessment. 
A future implementation would introduce explicit versioning and 
correction handling while preserving submission history.


**Is Die Hard a Christmas movie?**

You bet it is!
