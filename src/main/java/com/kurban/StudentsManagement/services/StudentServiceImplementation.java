package com.kurban.StudentsManagement.services;

import com.kurban.StudentsManagement.entity.Student;
import com.kurban.StudentsManagement.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentServiceImplementation implements StudentsService{
    private final StudentRepository studentRepository;

    public StudentServiceImplementation(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Override
    public List<Student> getAllStudentWithSort(String field){
        return studentRepository.findAll(Sort.by(field));
    }

    @Override
    public Page<Student> getAllStudetnsWithPagination(int offset, int pageSize,String field) {
        return studentRepository.findAll(PageRequest.of(offset,pageSize,Sort.by(field)));
    }
}
