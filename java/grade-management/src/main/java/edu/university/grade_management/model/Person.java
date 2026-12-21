package edu.university.grade_management.model;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
public class Person {

    private String institutionId;
    private String firstName;
    private String lastName;
    private List<String> courses;

}
