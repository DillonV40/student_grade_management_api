package edu.university.grade_management.controller;


import edu.university.grade_management.model.request.PostGradesRequest;
import edu.university.grade_management.model.response.PostGradesResponse;
import edu.university.grade_management.service.GradeManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/grade-management")
@RequiredArgsConstructor
public class GradeManagementController {

    private final GradeManagementService gradeManagementService;

    @PostMapping(path = "/grades",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PostGradesResponse> postGrades(@Valid @RequestBody PostGradesRequest postGradesRequest) {
        return new ResponseEntity<>(gradeManagementService.postGrades(postGradesRequest), HttpStatus.CREATED);
    }

}