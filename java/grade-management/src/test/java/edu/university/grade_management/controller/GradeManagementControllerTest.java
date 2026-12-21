package edu.university.grade_management.controller;

import edu.university.grade_management.model.AssessmentType;
import edu.university.grade_management.model.request.PostGradesRequest;
import edu.university.grade_management.model.response.PostGradesResponse;
import edu.university.grade_management.service.GradeManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GradeManagementController.class)
public class GradeManagementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GradeManagementService gradeManagementService;

    private PostGradesRequest postGradesRequest;
    private PostGradesResponse postGradesResponse;

    @BeforeEach
    void setUp() {
        postGradesRequest = new PostGradesRequest(
                "T001",
                "S001",
                "COP350",
                AssessmentType.HOMEWORK,
                "tr1",
                new BigDecimal(95)
        );

        postGradesResponse = new PostGradesResponse(
                "2354"
        );
    }

    @Test
    void successfulPostGrades() throws Exception {
        // arrange
        String requestBody = """
                {
                    "teacherId": "T001",
                    "studentId": "S001",
                    "courseId": "COP350",
                    "assessmentType": "HOMEWORK",
                    "assessmentId": "tr1",
                    "grade": 95
                }
                """;

        when(gradeManagementService.postGrades(any(PostGradesRequest.class)))
                .thenReturn(new PostGradesResponse("2354"));

        // Act & Assert
        mockMvc.perform(post("/v1/grade-management/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.transactionId").value("2354"));

        verify(gradeManagementService, times(1))
                .postGrades(any(PostGradesRequest.class));
    }

}
