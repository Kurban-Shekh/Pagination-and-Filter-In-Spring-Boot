package com.kurban.StudentsManagement.repository;

import com.kurban.StudentsManagement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student,Long> {
}
