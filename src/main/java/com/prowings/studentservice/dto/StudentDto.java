package com.prowings.studentservice.dto;

import com.prowings.studentservice.model.Student;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudentDto {

    // ── Request DTOs ──────────────────────────────────────────────

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateStudentRequest {

        @NotBlank(message = "First name is required")
        private String firstName;

        @NotBlank(message = "Last name is required")
        private String lastName;

        @Email(message = "Enter a valid email")
        @NotBlank(message = "Email is required")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;

        private String phoneNumber;
        private LocalDate dateOfBirth;
        private String city;
        private String bio;
        private Student.Gender gender;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UpdateStudentRequest {
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private LocalDate dateOfBirth;
        private String city;
        private String bio;
    }

    // ── Response DTO ─────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StudentResponse {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String phoneNumber;
        private LocalDate dateOfBirth;
        private String city;
        private String bio;
        private Student.Gender gender;
        private Student.StudentStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
