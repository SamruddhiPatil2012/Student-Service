package com.prowings.studentservice.service;

import com.prowings.studentservice.dto.StudentDto;
import com.prowings.studentservice.exception.StudentAlreadyExistsException;
import com.prowings.studentservice.exception.StudentNotFoundException;
import com.prowings.studentservice.model.Student;
import com.prowings.studentservice.repository.StudentRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;

    @Autowired
    private RestTemplate restTemplate;

    // CREATE
    @Transactional
    public StudentDto.StudentResponse createStudent(StudentDto.CreateStudentRequest req) {
        if (studentRepository.existsByEmail(req.getEmail())) {
            throw new StudentAlreadyExistsException("Email already registered: " + req.getEmail());
        }
        Student student = Student.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .password(req.getPassword())   // plain for now – no security layer
                .phoneNumber(req.getPhoneNumber())
                .dateOfBirth(req.getDateOfBirth())
                .city(req.getCity())
                .bio(req.getBio())
                .gender(req.getGender())
                .status(Student.StudentStatus.ACTIVE)
                .build();
        Student saved = studentRepository.save(student);
        log.info("Student created with id={}", saved.getId());
        return toResponse(saved);
    }

    // READ ONE
    @Transactional(readOnly = true)
    public StudentDto.StudentResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    // READ BY EMAIL
    @Transactional(readOnly = true)
    public StudentDto.StudentResponse getByEmail(String email) {
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new StudentNotFoundException("No student with email: " + email));
        return toResponse(student);
    }

    // READ ALL
    @Transactional(readOnly = true)
    public List<StudentDto.StudentResponse> getAll() {
        return studentRepository.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // SEARCH
    @Transactional(readOnly = true)
    public List<StudentDto.StudentResponse> search(String keyword) {
        return studentRepository.search(keyword)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // FILTER BY STATUS
    @Transactional(readOnly = true)
    public List<StudentDto.StudentResponse> getByStatus(Student.StudentStatus status) {
        return studentRepository.findByStatus(status)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // UPDATE
    @Transactional
    public StudentDto.StudentResponse updateStudent(Long id, StudentDto.UpdateStudentRequest req) {
        Student student = findOrThrow(id);
        if (req.getFirstName()   != null) student.setFirstName(req.getFirstName());
        if (req.getLastName()    != null) student.setLastName(req.getLastName());
        if (req.getPhoneNumber() != null) student.setPhoneNumber(req.getPhoneNumber());
        if (req.getDateOfBirth() != null) student.setDateOfBirth(req.getDateOfBirth());
        if (req.getCity()        != null) student.setCity(req.getCity());
        if (req.getBio()         != null) student.setBio(req.getBio());
        return toResponse(studentRepository.save(student));
    }

    // CHANGE STATUS
    @Transactional
    public StudentDto.StudentResponse changeStatus(Long id, Student.StudentStatus status) {
        Student student = findOrThrow(id);
        student.setStatus(status);
        return toResponse(studentRepository.save(student));
    }

    // DELETE
    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException("Student not found: " + id);
        }
        studentRepository.deleteById(id);
        log.info("Student deleted id={}", id);
    }

    // helper
    private Student findOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found: " + id));
    }

    private StudentDto.StudentResponse toResponse(Student s) {
        return StudentDto.StudentResponse.builder()
                .id(s.getId())
                .firstName(s.getFirstName())
                .lastName(s.getLastName())
                .email(s.getEmail())
                .phoneNumber(s.getPhoneNumber())
                .dateOfBirth(s.getDateOfBirth())
                .city(s.getCity())
                .bio(s.getBio())
                .gender(s.getGender())
                .status(s.getStatus())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }

    public String getStudentDetails() {
        // Use the Eureka application name "STUDENT-SERVICE" instead of localhost

        String response = restTemplate.getForObject("http://ENROLLMENT-SERVICE/api/enrollments/test",String.class);
            return "Student Details :"+response;
    }
    @CircuitBreaker(
            name = "enrollmentServiceCircuit",
            fallbackMethod = "enrollmentFallback")
    public String processStudentToTestCircuitBreaker() {

        return restTemplate.getForObject(
                "http://ENROLLMENT-SERVICE/api/enrollments/status",
                String.class);
    }

    public String enrollmentFallback(Throwable ex) {
        // Log the exception for debugging and visibility into failures
        log.warn("EnrollmentFallback invoked due to: {}", ex.toString());

        return "Enrollment Service is currently unavailable";
    }

}

