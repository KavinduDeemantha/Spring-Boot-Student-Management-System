package com.eei6369.studentmanagement.service;

import com.eei6369.studentmanagement.dto.StudentRequest;
import com.eei6369.studentmanagement.dto.StudentResponse;

import java.util.List;

public interface StudentService {

    StudentResponse createStudent(StudentRequest request);

    List<StudentResponse> getAllStudents();

    StudentResponse getStudentById(Long id);

    StudentResponse updateStudent(Long id, StudentRequest request);

    void deleteStudent(Long id);
}
