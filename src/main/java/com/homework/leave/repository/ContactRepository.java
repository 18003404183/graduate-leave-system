package com.homework.leave.repository;

import com.homework.leave.model.Contact;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    List<Contact> findByStudentIdOrderByIdDesc(Long studentId);
}
