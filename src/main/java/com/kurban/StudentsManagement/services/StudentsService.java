package com.kurban.StudentsManagement.services;

import com.kurban.StudentsManagement.entity.Student;
import org.springframework.data.domain.Page;

import java.util.List;

public interface StudentsService {
    List<Student> getAllStudents();
    Page<Student> getAllStudetnsWithPagination(int offset, int pageSize,String field);
    List<Student> getAllStudentWithSort(String field);
}
