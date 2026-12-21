package edu.university.grade_management.service;

import edu.university.grade_management.exception.AppException;
import edu.university.grade_management.model.Assessment;
import edu.university.grade_management.model.Student;
import edu.university.grade_management.model.Teacher;
import edu.university.grade_management.model.request.PostGradesRequest;
import edu.university.grade_management.model.response.PostGradesResponse;
import edu.university.grade_management.repository.AssessmentRepository;
import edu.university.grade_management.repository.StudentRepository;
import edu.university.grade_management.repository.TeacherRepository;
import edu.university.grade_management.util.AssessmentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Log4j2
public class GradeManagementService {

    private final AssessmentRepository assessmentRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final AssessmentMapper assessmentMapper;

    /**
     * This method receives a request from the controller.
     * @param postGradesRequest the validated request body from the user.
     * @return will return a response body to return to the client
     * which will contain the newly created transaction id.
     */
    public PostGradesResponse postGrades(PostGradesRequest postGradesRequest) {

        // The following conditions will throw a custom error and not allow the request to continue:
        // - Teacher is no longer employed.
        // - Student is not taking the specified course
        // - Student is no longer enrolled
        log.info("Attempting to validate teacher status");
        validateTeacher(postGradesRequest.getTeacherId(), postGradesRequest.getCourseId());
        log.info("Teacher and status checks passed successfully");

        log.info("Attempting to validate student status");
        validateStudent(postGradesRequest.getStudentId(), postGradesRequest.getCourseId());
        log.info("Student status checks passed successfully");

        return insertAssessmentRecord(postGradesRequest);
    }

    /**
     * insert a new assessment record once previous checks have completed.
     * @param postGradesRequest passed through to this service, a previously validated request body from the user
     * @return a response object ready to be sent to the client with the newly created transaction id
     */
    private PostGradesResponse insertAssessmentRecord(PostGradesRequest postGradesRequest) {
        log.info("Attempting to save new assessment record ");
        Assessment newAssessment = assessmentMapper.buildAssessment(postGradesRequest);

        try {
            assessmentRepository.insert(newAssessment);
        } catch (DataAccessException e) {
            log.error("Error attempting to insert database record", e);
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Assessment collection insertion error");
        }

        log.info("Assessment Saved successfully, operation complete.");

        return assessmentMapper.buildGradeResponse(newAssessment.getTransactionId());
    }

    /**
     * Find a teacher and throw errors if any data is inconsistent with business requirements
     */
    private void validateTeacher(String teacherId, String courseId) {
        Optional<Teacher> teacher;

        try {
            teacher = teacherRepository.findByInstitutionId(teacherId);
        } catch (DataAccessException e) {
            log.error("Failure to read teacher collection", e);
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Failure to read teacher collection");
        }

        if (teacher.isEmpty()) {
            log.error("Teacher can not be found in database, check failure");
            throw new AppException(HttpStatus.NOT_FOUND, "Teacher not found");
        }

        if (!teacher.get().isEmployed()) {
            log.error("Teacher is no longer employed, check failure");
            throw new AppException(HttpStatus.FORBIDDEN, "Teacher is unemployed");
        }

        if (!teacher.get().getCourses().contains(courseId)) {
            log.error("Teacher is not assigned to this course, check failure");
            throw new AppException(HttpStatus.FORBIDDEN, "Teacher is not assigned to this course");
        }
    }

    /**
     * Find a student and throw errors if any data is inconsistent with business requirements
     */
    private void validateStudent(String studentId, String courseId) {
        Optional<Student> student;

        try {
            student = studentRepository.findByInstitutionId(studentId);
        } catch (DataAccessException e) {
            log.error("Error attempting to read student collection", e);
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Failure to read student collection");
        }

        if (student.isEmpty()) {
            log.error("Student can not be found in Student collection");
            throw new AppException(HttpStatus.NOT_FOUND, "Student not found");
        }

        if (!student.get().isEnrolled()) {
            log.error("Student is not currently enrolled");
            throw new AppException(HttpStatus.UNPROCESSABLE_CONTENT, "Student is not currently enrolled");
        }

        if (!student.get().getCourses().contains(courseId)) {
            log.error("Student is not enrolled to this course");
            throw new AppException(HttpStatus.UNPROCESSABLE_CONTENT, "Student is not enrolled in this course");
        }
    }

}