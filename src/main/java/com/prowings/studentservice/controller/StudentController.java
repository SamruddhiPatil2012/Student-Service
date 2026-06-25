package com.prowings.studentservice.controller;

import com.prowings.studentservice.dto.StudentDto;
import com.prowings.studentservice.model.Student;
import com.prowings.studentservice.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // 1. Imported Slf4j
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Slf4j // 2. Added Slf4j Annotation
public class StudentController {

    private final StudentService studentService;

    // POST /api/students
    @PostMapping
    public ResponseEntity<StudentDto.StudentResponse> create(
            @Valid @RequestBody StudentDto.CreateStudentRequest request) {
        log.info("Received request to create a new student with email: {}", request.getEmail());
        StudentDto.StudentResponse response = studentService.createStudent(request);
        log.info("Successfully created student with ID: {}", response.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/students
    @GetMapping
    public ResponseEntity<List<StudentDto.StudentResponse>> getAll() {
        log.info("Received request to fetch all students");
        List<StudentDto.StudentResponse> list = studentService.getAll();
        log.info("Fetched {} students successfully", list.size());
        return ResponseEntity.ok(list);
    }

    // GET /api/students/{id}
    @GetMapping("/{id}")
    public ResponseEntity<StudentDto.StudentResponse> getById(@PathVariable Long id) {
        log.info("Received request to fetch student details for ID: {}", id);
        StudentDto.StudentResponse response = studentService.getById(id);
        log.info("Successfully fetched student details for ID: {}", id);
        return ResponseEntity.ok(response);
    }

    // GET /api/students/email/{email}
    @GetMapping("/email/{email}")
    public ResponseEntity<StudentDto.StudentResponse> getByEmail(@PathVariable String email) {
        log.info("Received request to fetch student for email: {}", email);
        return ResponseEntity.ok(studentService.getByEmail(email));
    }

    // GET /api/students/search?keyword=abc
    @GetMapping("/search")
    public ResponseEntity<List<StudentDto.StudentResponse>> search(@RequestParam String keyword) {
        log.info("Received request to search students with keyword: '{}'", keyword);
        return ResponseEntity.ok(studentService.search(keyword));
    }

    // GET /api/students/status/{status}
    @GetMapping("/status/{status}")
    public ResponseEntity<List<StudentDto.StudentResponse>> getByStatus(
            @PathVariable Student.StudentStatus status) {
        log.info("Received request to fetch students with status: {}", status);
        return ResponseEntity.ok(studentService.getByStatus(status));
    }

    // PUT /api/students/{id}
    @PutMapping("/{id}")
    public ResponseEntity<StudentDto.StudentResponse> update(
            @PathVariable Long id,
            @RequestBody StudentDto.UpdateStudentRequest request) {
        log.info("Received request to update student ID: {}", id);
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }

    // PATCH /api/students/{id}/status?status=INACTIVE
    @PatchMapping("/{id}/status")
    public ResponseEntity<StudentDto.StudentResponse> changeStatus(
            @PathVariable Long id,
            @RequestParam Student.StudentStatus status) {
        log.info("Received request to change status of student ID: {} to {}", id, status);
        return ResponseEntity.ok(studentService.changeStatus(id, status));
    }

    // DELETE /api/students/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        log.warn("Received request to delete student ID: {}", id);
        studentService.deleteStudent(id);
        log.info("Successfully deleted student ID: {}", id);
        return ResponseEntity.ok("Student deleted successfully");
    }

    @GetMapping("/testCircuitBreaker")
    public String testCircuitBreaker() {
        return studentService.processStudentToTestCircuitBreaker();
    }
}