package com.eei6369.studentmanagement.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void returnsConsistentNotFoundError() {
        MockHttpServletRequest request = request("/api/students/44");

        var response = handler.handleStudentNotFound(new StudentNotFoundException(44L), request);

        assertEquals(404, response.getStatusCode().value());
        assertEquals(404, response.getBody().status());
        assertEquals("Not Found", response.getBody().error());
        assertEquals("/api/students/44", response.getBody().path());
        assertFalse(response.getBody().message().isBlank());
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void doesNotExposeDatabaseFailureDetails() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/students");

        var response = handler.handleDatabaseError(request);

        assertEquals(503, response.getStatusCode().value());
        assertEquals("The database operation could not be completed.", response.getBody().message());
        assertFalse(response.getBody().message().contains("password"));
    }

    @Test
    void doesNotExposeUnexpectedExceptionDetails() {
        HttpServletRequest request = request("/api/students");

        var response = handler.handleUnexpectedError(request);

        assertEquals(500, response.getStatusCode().value());
        assertEquals("An unexpected error occurred.", response.getBody().message());
    }

    private MockHttpServletRequest request(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(path);
        return request;
    }
}
