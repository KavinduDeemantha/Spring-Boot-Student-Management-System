package com.eei6369.studentmanagement.dto;

import java.time.Instant;
import java.time.LocalDate;

public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String course,
        LocalDate enrollmentDate,
        Instant createdAt,
        Instant updatedAt
) {
}
