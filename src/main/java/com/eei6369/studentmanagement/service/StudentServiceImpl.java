package com.eei6369.studentmanagement.service;

import com.eei6369.studentmanagement.dto.StudentRequest;
import com.eei6369.studentmanagement.dto.StudentResponse;
import com.eei6369.studentmanagement.entity.Student;
import com.eei6369.studentmanagement.exception.DuplicateEmailException;
import com.eei6369.studentmanagement.exception.StudentNotFoundException;
import com.eei6369.studentmanagement.repository.StudentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public StudentResponse createStudent(StudentRequest request) {
        String email = normalizeEmail(request.email());
        ensureEmailIsAvailable(email, null);

        Student student = new Student(
                clean(request.firstName()),
                clean(request.lastName()),
                email,
                cleanOptional(request.phoneNumber()),
                clean(request.course()),
                request.enrollmentDate() == null ? LocalDate.now() : request.enrollmentDate());
        return save(student);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return toResponse(findStudent(id));
    }

    @Override
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = findStudent(id);
        String email = normalizeEmail(request.email());
        ensureEmailIsAvailable(email, id);

        student.setFirstName(clean(request.firstName()));
        student.setLastName(clean(request.lastName()));
        student.setEmail(email);
        student.setPhoneNumber(cleanOptional(request.phoneNumber()));
        student.setCourse(clean(request.course()));
        if (request.enrollmentDate() != null) {
            student.setEnrollmentDate(request.enrollmentDate());
        }
        return save(student);
    }

    @Override
    public void deleteStudent(Long id) {
        studentRepository.delete(findStudent(id));
    }

    private StudentResponse save(Student student) {
        try {
            return toResponse(studentRepository.saveAndFlush(student));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateEmailException();
        }
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureEmailIsAvailable(String email, Long currentStudentId) {
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            boolean sameStudent = currentStudentId != null
                    && studentRepository.findById(currentStudentId)
                    .map(student -> student.getEmail().equalsIgnoreCase(email))
                    .orElse(false);
            if (!sameStudent) {
                throw new DuplicateEmailException();
            }
        }
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getPhoneNumber(),
                student.getCourse(),
                student.getEnrollmentDate(),
                student.getCreatedAt(),
                student.getUpdatedAt());
    }

    private String normalizeEmail(String email) {
        return clean(email).toLowerCase(java.util.Locale.ROOT);
    }

    private String clean(String value) {
        return value.trim();
    }

    private String cleanOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
