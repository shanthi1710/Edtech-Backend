package com.project.project.controller.superteacher;

import com.project.project.io.StudentDetailsResponse;
import com.project.project.io.SuperTeacherRequest;
import com.project.project.io.SuperTeacherResponse;


import com.project.project.io.SuperTeacherUpdateStudentRequest;
import com.project.project.service.student.StudentService;
import com.project.project.service.superteacher.SuperTeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/super-teacher")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_TEACHER')")
public class AdminStudentController {

    private final SuperTeacherService superTeacherService;
    private final StudentService studentService;

    @PostMapping("/student/add")
    public String addStudent(@RequestBody SuperTeacherRequest request) {
        superTeacherService.addUser(request);
        return "Student added successfully";
    }

    @GetMapping("/students/class/{classId}")
    public List<SuperTeacherResponse> getStudentsByClass(
            @PathVariable Long classId
    ) {
        return superTeacherService.getStudentsByClass(classId);
    }

    @GetMapping("/students-with-class")
    public List<SuperTeacherResponse> getAllStudentsWithClass() {
        return superTeacherService.getAllStudentsWithClass();
    }

    @GetMapping("/students/unassigned")
    public List<SuperTeacherResponse> getUnassignedStudents() {
        return superTeacherService.getUnassignedStudents();
    }

    @DeleteMapping("/students/{studentId}/remove")
    public String removeStudentFromClass(@PathVariable Long studentId) {
        superTeacherService.removeStudentFromClass(studentId);
        return "Student removed from class successfully";
    }

    @DeleteMapping("/students/{studentId}")
    public String removeStudent(@PathVariable Long studentId) {
        superTeacherService.removeStudent(studentId);
        return "Student removed from class successfully";
    }

    @PutMapping("/students/{studentId}")
    public String restoreStudent(
            @PathVariable Long studentId
    ) {
        superTeacherService.restoreStudent(studentId);
        return "Student restored to class successfully";
    }

    @GetMapping("/students/{studentId}")
    public StudentDetailsResponse getStudent(@PathVariable Long studentId) {
        return studentService.getStudentDetails(studentId);
    }

    @PutMapping("/students/{id}/update")
    public String updateStudent(@PathVariable Long id,
                                @RequestBody SuperTeacherUpdateStudentRequest req) {
        studentService.updateFullStudent(id, req);
        return "Student updated with class";
    }

}
