package edu.university.grade_management.service;

import edu.university.grade_management.exception.AppException;
import edu.university.grade_management.model.Assessment;
import edu.university.grade_management.model.AssessmentType;
import edu.university.grade_management.model.Student;
import edu.university.grade_management.model.Teacher;
import edu.university.grade_management.model.request.PostGradesRequest;
import edu.university.grade_management.repository.AssessmentRepository;
import edu.university.grade_management.repository.StudentRepository;
import edu.university.grade_management.repository.TeacherRepository;
import edu.university.grade_management.util.AssessmentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GradeManagementServiceTest {

    @InjectMocks private GradeManagementService gradeManagementService;
    @Mock private AssessmentRepository assessmentRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private TeacherRepository teacherRepository;
    @Spy
    private AssessmentMapper assessmentMapper = new AssessmentMapper();

    private PostGradesRequest request;
    private Student student;
    private Teacher teacher;

    @BeforeEach
    void setUp() {
        request = new PostGradesRequest("T001", "S001", "CIS200", AssessmentType.HOMEWORK, "tr11", new BigDecimal(95));

        student = Student.builder()
                .institutionId("S001")
                .firstName("Lena")
                .lastName("Ortiz")
                .courses(List.of("CIS200"))
                .enrolled(true)
                .build();

        teacher = Teacher.builder()
                .institutionId("T001")
                .firstName("Luke")
                .lastName("Smith")
                .courses(List.of("CIS200"))
                .employed(true)
                .build();
    }

    @Test
    void successfulInsert() {
        // Arrange
        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenReturn(Optional.of(teacher));

        when(studentRepository.findByInstitutionId(request.getStudentId()))
                .thenReturn(Optional.of(student));

        when(assessmentRepository.insert(any(Assessment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        var response = gradeManagementService.postGrades(request);

        // Assert
        assertNotNull(response);
        assertNotNull(response.getTransactionId());

        assertTrue(
                response.getTransactionId().matches("[0-9]{4}")
        );

        verify(assessmentRepository, times(1))
                .insert(any(Assessment.class));
    }


    @Test
    void teacherUnemployed() {
        // Arrange
        teacher.setEmployed(false);

        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenReturn(Optional.of(teacher));

        // Act & Assert
        AppException exception = assertThrows(
                AppException.class,
                () -> gradeManagementService.postGrades(request));

        // Assert
        assertEquals("Teacher is unemployed",
                exception.getMessage());

        verify(assessmentRepository, times(0))
                .insert(any(Assessment.class));
    }

    @Test
    void teacherDoesNotHaveCourse() {
        //Arrange
        teacher.setCourses(List.of("ABC", "XYZ"));

        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenReturn(Optional.of(teacher));

        // Act & Assert
        AppException exception = assertThrows(
                AppException.class,
                () -> gradeManagementService.postGrades(request));

        // Assert
        assertEquals("Teacher is not assigned to this course",
                exception.getMessage());

        verify(assessmentRepository, times(0))
                .insert(any(Assessment.class));
    }

    @Test
    void teacherDoesNotExist() {
        // Arrange
        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenReturn(Optional.empty());

        // act & assert
        AppException exception = assertThrows(
                AppException.class,
                () -> gradeManagementService.postGrades(request));

        // Assert
        assertEquals("Teacher not found",
                exception.getMessage());

        verify(assessmentRepository, times(0))
                .insert(any(Assessment.class));
    }

    @Test
    void studentDoesNotHaveCourse() {
        // Arrange
        student.setCourses(List.of(""));

        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenReturn(Optional.of(teacher));

        when(studentRepository.findByInstitutionId(request.getStudentId()))
                .thenReturn(Optional.of(student));

        // Act & Assert
        AppException exception = assertThrows(
                AppException.class,
                () -> gradeManagementService.postGrades(request));

        // Assert
        assertEquals("Student is not enrolled in this course",
                exception.getMessage());

        verify(assessmentRepository, times(0))
                .insert(any(Assessment.class));
    }

    @Test
    void studentIsNotEnrolled() {
        // Arrange
        student.setEnrolled(false);

        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenReturn(Optional.of(teacher));

        when(studentRepository.findByInstitutionId(request.getStudentId()))
                .thenReturn(Optional.of(student));

        // Act & Assert
        AppException exception = assertThrows(
                AppException.class,
                () -> gradeManagementService.postGrades(request));

        // Assert
        assertEquals("Student is not currently enrolled",
                exception.getMessage());

        verify(assessmentRepository, times(0))
                .insert(any(Assessment.class));
    }

    @Test
    void studentDoesNotExist() {
        // Arrange
        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenReturn(Optional.of(teacher));

        when(studentRepository.findByInstitutionId(request.getStudentId()))
                .thenReturn(Optional.empty());

        // Act & Assert
        AppException exception = assertThrows(
                AppException.class,
                () -> gradeManagementService.postGrades(request));

        // Assert
        assertEquals("Student not found",
                exception.getMessage());

        verify(assessmentRepository, times(0))
                .insert(any(Assessment.class));
    }

    @Test
    void databaseReadErrorTeacher() {
        // Arrange
        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenThrow(DataAccessResourceFailureException.class);

        // Act & Assert
        AppException exception = assertThrows(
                AppException.class,
                () -> gradeManagementService.postGrades(request));

        // Assert
        assertEquals("Failure to read teacher collection",
                exception.getMessage());

        verify(assessmentRepository, times(0))
                .insert(any(Assessment.class));
    }

    @Test
    void databaseReadErrorStudent() {
        // Arrange
        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenReturn(Optional.of(teacher));

        when(studentRepository.findByInstitutionId(request.getStudentId()))
                .thenThrow(DataAccessResourceFailureException.class);

        // Act & Assert
        AppException exception = assertThrows(
                AppException.class,
                () -> gradeManagementService.postGrades(request));

        // Assert
        assertEquals("Failure to read student collection",
                exception.getMessage());

        verify(assessmentRepository, times(0))
                .insert(any(Assessment.class));
    }

    @Test
    void databaseInsertError() {
        // Arrange
        when(teacherRepository.findByInstitutionId(request.getTeacherId()))
                .thenReturn(Optional.of(teacher));

        when(studentRepository.findByInstitutionId(request.getStudentId()))
                .thenReturn(Optional.of(student));

        when(assessmentRepository.insert(any(Assessment.class)))
                .thenThrow(DataAccessResourceFailureException.class);

        // Act & Assert
        AppException exception = assertThrows(
                AppException.class,
                () -> gradeManagementService.postGrades(request));

        // Assert
        assertEquals("Assessment collection insertion error",
                exception.getMessage());

        verify(assessmentRepository, times(1))
                .insert(any(Assessment.class));
    }
}
