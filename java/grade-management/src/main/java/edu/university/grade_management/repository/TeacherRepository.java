package edu.university.grade_management.repository;

import edu.university.grade_management.model.Teacher;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TeacherRepository extends MongoRepository<Teacher, String> {
    Optional<Teacher> findByInstitutionId(String id);
}
