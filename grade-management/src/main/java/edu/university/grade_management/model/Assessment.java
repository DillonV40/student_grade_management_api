package edu.university.grade_management.model;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Builder
@Document(collection = "assessments")
@CompoundIndex(
        name = "student_course_idx",
        def = "{'studentId': 1, 'courseId': 1}"
)
public class Assessment {

    @Id
    private String id;

    @Indexed(unique = true)
    private String transactionId;

    private String studentId;
    private String teacherId;
    private String courseId;
    private String assessmentId;
    private AssessmentType assessmentType;
    private BigDecimal score;
    private LocalDateTime submittedAt;
}
