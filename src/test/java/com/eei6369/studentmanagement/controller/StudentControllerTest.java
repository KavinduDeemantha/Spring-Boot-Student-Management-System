package com.eei6369.studentmanagement.controller;

import com.eei6369.studentmanagement.dto.StudentRequest;
import com.eei6369.studentmanagement.dto.StudentResponse;
import com.eei6369.studentmanagement.service.StudentService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StudentControllerTest {

    private final StudentService studentService = mock(StudentService.class);
    private final StudentController controller = new StudentController(studentService);

    @Test
    void createsStudentAndReturnsCreatedLocation() {
        StudentResponse student = student(12L);
        when(studentService.createStudent(request())).thenReturn(student);

        var response = controller.createStudent(request());

        assertEquals(201, response.getStatusCode().value());
        assertEquals("/api/students/12", response.getHeaders().getLocation().toString());
        assertEquals(student, response.getBody());
    }

    @Test
    void retrievesAllStudents() {
        List<StudentResponse> students = List.of(student(1L));
        when(studentService.getAllStudents()).thenReturn(students);

        var response = controller.getAllStudents();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(students, response.getBody());
    }

    @Test
    void retrievesStudentById() {
        StudentResponse student = student(12L);
        when(studentService.getStudentById(12L)).thenReturn(student);

        var response = controller.getStudentById(12L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(student, response.getBody());
    }

    @Test
    void updatesStudent() {
        StudentRequest request = request();
        StudentResponse student = student(12L);
        when(studentService.updateStudent(12L, request)).thenReturn(student);

        var response = controller.updateStudent(12L, request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(student, response.getBody());
    }

    @Test
    void deletesStudentAndReturnsNoContent() {
        var response = controller.deleteStudent(12L);

        assertEquals(204, response.getStatusCode().value());
        assertNull(response.getBody());
        verify(studentService).deleteStudent(12L);
    }

    private StudentRequest request() {
        return new StudentRequest("Jane", "Doe", "jane@example.com", null, "Computing",
                LocalDate.of(2025, 9, 1));
    }

    private StudentResponse student(Long id) {
        return new StudentResponse(id, "Jane", "Doe", "jane@example.com", null, "Computing",
                LocalDate.of(2025, 9, 1), Instant.parse("2025-09-01T00:00:00Z"),
                Instant.parse("2025-09-01T00:00:00Z"));
    }
}
