package com.kurban.StudentsManagement.controller;

import com.kurban.StudentsManagement.dto.APIResponse;
import com.kurban.StudentsManagement.entity.Student;
import com.kurban.StudentsManagement.services.StudentsService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentsService studentsService;

    public StudentController(StudentsService studentsService) {
        this.studentsService = studentsService;
    }

    @GetMapping("/all")
    public APIResponse<List<Student>> getAllStudent(){
        List<Student> allStudents = studentsService.getAllStudents();
        return new APIResponse<>(allStudents.size(),allStudents);
    }

    @GetMapping("/all/{field}")
    public APIResponse<List<Student>> getAllStudentWithSortBy(@PathVariable  String field){
        List<Student> response = studentsService.getAllStudentWithSort(field);
        return new APIResponse<>(response.size(),response);
    }

    @GetMapping("/all/pagination")
    public APIResponse<Page<Student>> getAllStudentWithPagination(@RequestParam int offset, @RequestParam int pageSize,@RequestParam String field){
        Page<Student> students = studentsService.getAllStudetnsWithPagination(offset,pageSize,field);
        return new APIResponse<>(students.getSize(),students);
    }
}
