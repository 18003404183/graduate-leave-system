package com.homework.leave.repository;

import com.homework.leave.model.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByStudentNo(String studentNo);

    List<Student> findByNameContainingOrStudentNoContaining(String name, String studentNo);
}
