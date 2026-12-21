package edu.university.grade_management.model.request;

import edu.university.grade_management.model.AssessmentType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostGradesRequest {

    @NotBlank(message =  "Teacher Id is required")
    private String teacherId;

    @NotBlank(message =  "Student Id is required")
    private String studentId;

    @NotBlank(message = "Course Id is required")
    private String courseId;

    @NotNull(message = "Assessment Type is required")
    private AssessmentType assessmentType;

    @NotBlank(message = "Assessment Id is required")
    private String assessmentId;

    @NotNull(message =  "Grade is required")
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    private BigDecimal grade;
}
