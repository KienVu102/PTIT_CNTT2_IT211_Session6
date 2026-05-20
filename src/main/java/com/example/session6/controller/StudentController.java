package com.example.session6.controller;

import com.example.session6.entity.Student;
import com.example.session6.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return studentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        if (student == null || student.getId() != null || isInvalidRequiredFields(student)) {
            return ResponseEntity.badRequest().build();
        }

        Student newStudent = new Student();
        newStudent.setFullName(student.getFullName().trim());
        newStudent.setEmail(student.getEmail().trim());
        newStudent.setGpa(student.getGpa());

        Student savedStudent = studentRepository.save(newStudent);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student request) {
        if (request == null || isInvalidRequiredFields(request)) {
            return ResponseEntity.badRequest().build();
        }

        Optional<Student> current = studentRepository.findById(id);
        if (current.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Student student = current.get();
        student.setFullName(request.getFullName().trim());
        student.setEmail(request.getEmail().trim());
        student.setGpa(request.getGpa());

        Student updatedStudent = studentRepository.save(student);
        return ResponseEntity.ok(updatedStudent);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Student> patchStudent(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Optional<Student> current = studentRepository.findById(id);
        if (current.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (updates == null || updates.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Student student = current.get();
        for (Map.Entry<String, Object> entry : updates.entrySet()) {
            String field = entry.getKey();
            Object value = entry.getValue();

            if (!applyPatchField(student, field, value)) {
                return ResponseEntity.badRequest().build();
            }
        }

        Student updatedStudent = studentRepository.save(student);
        return ResponseEntity.ok(updatedStudent);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        studentRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isInvalidRequiredFields(Student student) {
        return isBlank(student.getFullName()) || isBlank(student.getEmail()) || student.getGpa() == null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean applyPatchField(Student student, String field, Object value) {
        switch (field) {
            case "fullName":
                if (!(value instanceof String) || isBlank((String) value)) {
                    return false;
                }
                student.setFullName(((String) value).trim());
                return true;
            case "email":
                if (!(value instanceof String) || isBlank((String) value)) {
                    return false;
                }
                student.setEmail(((String) value).trim());
                return true;
            case "gpa":
                if (value == null) {
                    return false;
                }
                if (value instanceof Number numberValue) {
                    student.setGpa(numberValue.doubleValue());
                    return true;
                }
                if (value instanceof String stringValue) {
                    try {
                        student.setGpa(Double.parseDouble(stringValue));
                        return true;
                    } catch (NumberFormatException ignored) {
                        return false;
                    }
                }
                return false;
            default:
                return false;
        }
    }
}
