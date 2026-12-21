# Student Grade Management API

I built this Spring Boot API to let teachers record assessment grades for individual students. Before saving a grade in MongoDB, the API checks that the teacher is employed and assigned to the course, and that the student is currently enrolled in that course.

## Run locally

You'll need JDK 25, a running MongoDB instance, and the MongoDB Shell (`mongosh`). The project includes the Maven wrapper.

From the repository root, set `dbUrl` and create a teacher and student who share the course `CS101`. Use a local development database since these commands update any existing records with the same IDs.

```sh
cd grade-management
export dbUrl='mongodb://localhost:27017/grade_management_demo'

mongosh "$dbUrl" --eval '
  db.teachers.updateOne(
    { institutionId: "T001" },
    { $set: { employed: true, courses: ["CS101"] } },
    { upsert: true }
  )
  db.students.updateOne(
    { institutionId: "S001" },
    { $set: { enrolled: true, courses: ["CS101"] } },
    { upsert: true }
  )
'

./mvnw spring-boot:run
```

If you use the [seed files](grade-management/seed/) instead, rename `institutionID` to `institutionId` and add the boolean fields `employed` for teachers and `enrolled` for students. Set both to `true` for the example below.

## Post a grade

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

| HTTP status | Reason |
| --- | --- |
| 400 Bad Request | A required field is missing or the grade is outside the allowed range. |
| 403 Forbidden | The teacher is no longer employed or isn't assigned to the course. |
| 404 Not Found | The teacher or student ID doesn't match a record. |
| 422 Unprocessable Content | The student is no longer enrolled or isn't taking the course. |
| 500 Internal Server Error | A database operation failed or an unexpected error occurred. |

## Run the tests

From `grade-management/`, run `./mvnw test`. The controller tests cover HTTP requests and responses. The service tests use Mockito to check the grading rules without a running MongoDB instance.

## Q&A

**How did you use AI?**

I made the architecture decisions and wrote the application code. I used AI to review my code for maintainability and help refine this README.

**Is Die Hard a Christmas movie?**

You bet it is!
