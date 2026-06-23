package com.prowings.studentservice.repository;


import com.prowings.studentservice.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Student> findByStatus(Student.StudentStatus status);

    List<Student> findByCity(String city);

    @Query("SELECT s FROM Student s WHERE " +
            "LOWER(s.firstName) LIKE LOWER(CONCAT('%',:keyword,'%')) OR " +
            "LOWER(s.lastName)  LIKE LOWER(CONCAT('%',:keyword,'%')) OR " +
            "LOWER(s.email)     LIKE LOWER(CONCAT('%',:keyword,'%'))")
    List<Student> search(String keyword);
}
