package com.prowings.studentservice.controller;

import com.prowings.studentservice.dto.StudentDto;
import com.prowings.studentservice.model.Student;
import com.prowings.studentservice.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    // POST /api/students
    @PostMapping
    public ResponseEntity<StudentDto.StudentResponse> create(
            @Valid @RequestBody StudentDto.CreateStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentService.createStudent(request));
    }

    // GET /api/students
    @GetMapping
    public ResponseEntity<List<StudentDto.StudentResponse>> getAll() {
        return ResponseEntity.ok(studentService.getAll());
    }

    // GET /api/students/{id}
    @GetMapping("/{id}")
    public ResponseEntity<StudentDto.StudentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getById(id));
    }

    // GET /api/students/email/{email}
    @GetMapping("/email/{email}")
    public ResponseEntity<StudentDto.StudentResponse> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(studentService.getByEmail(email));
    }

    // GET /api/students/search?keyword=abc
    @GetMapping("/search")
    public ResponseEntity<List<StudentDto.StudentResponse>> search(@RequestParam String keyword) {
        return ResponseEntity.ok(studentService.search(keyword));
    }

    // GET /api/students/status/{status}
    @GetMapping("/status/{status}")
    public ResponseEntity<List<StudentDto.StudentResponse>> getByStatus(
            @PathVariable Student.StudentStatus status) {
        return ResponseEntity.ok(studentService.getByStatus(status));
    }

    // PUT /api/students/{id}
    @PutMapping("/{id}")
    public ResponseEntity<StudentDto.StudentResponse> update(
            @PathVariable Long id,
            @RequestBody StudentDto.UpdateStudentRequest request) {
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }

    // PATCH /api/students/{id}/status?status=INACTIVE
    @PatchMapping("/{id}/status")
    public ResponseEntity<StudentDto.StudentResponse> changeStatus(
            @PathVariable Long id,
            @RequestParam Student.StudentStatus status) {
        return ResponseEntity.ok(studentService.changeStatus(id, status));
    }

    // DELETE /api/students/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok("Student deleted successfully");
    }
}

