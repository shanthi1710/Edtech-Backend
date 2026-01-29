package com.project.project.controller.superteacher;

import com.project.project.io.AssignStudentRequest;
import com.project.project.io.StudentResponse;
import com.project.project.service.superteacher.SuperTeacherStudentAssignmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-teacher/class-students")
@RequiredArgsConstructor
public class AdminStudentAssignClassController {

    private final SuperTeacherStudentAssignmentService assignmentService;

    // ADD STUDENT TO CLASS
    @PostMapping
    public String assignStudent(@Valid @RequestBody AssignStudentRequest request) {
        assignmentService.assignStudentToClass(
                request.getClassId(),
                request.getStudentId()
        );
        return "Student added to class successfully";
    }

    // VIEW STUDENTS OF A CLASS
    @GetMapping("/{classId}")
    public List<StudentResponse> getStudents(@PathVariable Long classId) {
        return assignmentService.getStudentsOfClass(classId);
    }
}
