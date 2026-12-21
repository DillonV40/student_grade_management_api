package edu.university.grade_management.repository;

import edu.university.grade_management.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface StudentRepository extends MongoRepository<Student, String> {
    Optional<Student> findByInstitutionId(String id);
}
