package com.eei6369.studentmanagement.service;

import com.eei6369.studentmanagement.dto.StudentRequest;
import com.eei6369.studentmanagement.dto.StudentResponse;
import com.eei6369.studentmanagement.entity.Student;
import com.eei6369.studentmanagement.exception.DuplicateEmailException;
import com.eei6369.studentmanagement.exception.StudentNotFoundException;
import com.eei6369.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    @Test
    void createsStudentAndNormalizesFields() {
        when(studentRepository.existsByEmailIgnoreCase("jane@example.com")).thenReturn(false);
        when(studentRepository.saveAndFlush(any(Student.class))).thenAnswer(invocation -> {
            Student student = invocation.getArgument(0);
            student.setId(7L);
            return student;
        });

        StudentResponse response = studentService.createStudent(new StudentRequest(
                " Jane ", " Doe ", " JANE@Example.com ", " 555-0100 ", " Computing ", null));

        assertEquals(7L, response.id());
        assertEquals("Jane", response.firstName());
        assertEquals("jane@example.com", response.email());
        assertEquals("555-0100", response.phoneNumber());
        assertEquals(LocalDate.now(), response.enrollmentDate());
    }

    @Test
    void rejectsDuplicateEmail() {
        when(studentRepository.existsByEmailIgnoreCase("jane@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> studentService.createStudent(
                request("Jane", "Doe", "jane@example.com", null, "Computing")));
    }

    @Test
    void getsStudentById() {
        Student student = student(5L, "jane@example.com");
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));

        StudentResponse response = studentService.getStudentById(5L);

        assertEquals(5L, response.id());
        assertEquals("jane@example.com", response.email());
    }

    @Test
    void reportsMissingStudent() {
        when(studentRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(404L));
    }

    @Test
    void getsAllStudents() {
        when(studentRepository.findAll()).thenReturn(List.of(student(1L, "one@example.com")));

        List<StudentResponse> result = studentService.getAllStudents();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).id());
    }

    @Test
    void updatesStudent() {
        Student student = student(5L, "jane@example.com");
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));
        when(studentRepository.existsByEmailIgnoreCase("jane.new@example.com")).thenReturn(false);
        when(studentRepository.saveAndFlush(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentResponse response = studentService.updateStudent(5L,
                request("Janet", "Doe", "jane.new@example.com", null, "Engineering"));

        assertEquals("Janet", response.firstName());
        assertEquals("jane.new@example.com", response.email());
        assertEquals("Engineering", response.course());
    }

    @Test
    void deletesStudent() {
        Student student = student(5L, "jane@example.com");
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));

        studentService.deleteStudent(5L);

        verify(studentRepository).delete(student);
    }

    private StudentRequest request(String firstName, String lastName, String email,
                                   String phoneNumber, String course) {
        return new StudentRequest(firstName, lastName, email, phoneNumber, course,
                LocalDate.of(2025, 9, 1));
    }

    private Student student(Long id, String email) {
        Student student = new Student("Jane", "Doe", email, null, "Computing",
                LocalDate.of(2025, 9, 1));
        student.setId(id);
        return student;
    }
}
