package com.project.project.controller.superteacher;

import com.project.project.io.AssignTeacherRequest;
import com.project.project.io.TeacherResponse;


import com.project.project.service.superteacher.SuperTeacherClassAssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-teacher/class-teachers")
@RequiredArgsConstructor
public class AdminTeacherAssignClassController {

    private final SuperTeacherClassAssignmentService assignmentService;

    // ASSIGN TEACHER TO CLASS
    @PostMapping
    public String assignTeacher(@Valid @RequestBody AssignTeacherRequest request) {
        assignmentService.assignTeacherToClass(
                request.getClassId(),
                request.getTeacherId()
        );
        return "Teacher assigned to class successfully";
    }

    // VIEW TEACHERS OF A CLASS
    @GetMapping("/class/{classId}/teachers")
    public List<TeacherResponse> getTeachers(@PathVariable Long classId) {
        return assignmentService.getTeachersOfClass(classId);
    }

}
