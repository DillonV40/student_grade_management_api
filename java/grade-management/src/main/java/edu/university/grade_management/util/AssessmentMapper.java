package edu.university.grade_management.util;

import edu.university.grade_management.model.Assessment;
import edu.university.grade_management.model.request.PostGradesRequest;
import edu.university.grade_management.model.response.PostGradesResponse;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Component
public class AssessmentMapper {

    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateTransactionId() {
        return String.format("%04d", RANDOM.nextInt(10000));
    }

    public Assessment buildAssessment(PostGradesRequest postGradesRequest) {
        return Assessment.builder()
                .transactionId(generateTransactionId())
                .teacherId(postGradesRequest.getTeacherId())
                .studentId(postGradesRequest.getStudentId())
                .assessmentType(postGradesRequest.getAssessmentType())
                .submittedAt(LocalDateTime.now())
                .score(postGradesRequest.getGrade())
                .courseId(postGradesRequest.getCourseId())
                .assessmentId(postGradesRequest.getAssessmentId())
                .build();
    }

    public PostGradesResponse buildGradeResponse(String transactionId) {
        return PostGradesResponse.builder()
                .transactionId(transactionId)
                .build();
    }
}
