package com.project.project.controller.superteacher;

import com.project.project.io.SuperTeacherRequest;
import com.project.project.io.SuperTeacherResponse;

import com.project.project.io.SuperTeacherUpdateTeacherRequest;
import com.project.project.io.TeacherDetailsResponse;
import com.project.project.service.superteacher.SuperTeacherService;
import com.project.project.service.teacher.TeacherService;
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
public class AdminTeacherController {

    private final SuperTeacherService superTeacherService;
    private final TeacherService teacherService;


    @PostMapping("/teacher/add")
    public String addTeacher(@RequestBody SuperTeacherRequest request) {
        superTeacherService.addUser(request);
        return "Teacher added successfully";
    }




    @GetMapping("/teachers")
    public List<SuperTeacherResponse> getAllTeachers() {
        return superTeacherService.getAllTeachers();
    }

    // Get teacher info
    @GetMapping("/teachers/{id}")
    public TeacherDetailsResponse get(@PathVariable Long id) {
        return teacherService.getTeacher(id);
    }


    // Update teacher
    @PutMapping("/teachers/{id}")
    public String update(@PathVariable Long id,
                         @RequestBody SuperTeacherUpdateTeacherRequest req) {
        teacherService.updateTeacher(id, req);
        return "Teacher updated";
    }

    // Unassign from class
    @DeleteMapping("/teachers/{teacherId}/class/{classId}")
    public String unassign(
            @PathVariable("teacherId") Long teacherId,
            @PathVariable("classId") Long classId
    ) {
        teacherService.unassignTeacherFromClass(teacherId, classId);
        return "Teacher removed from class";
    }


    // Deactivate
    @DeleteMapping("/teachers/{id}")
    public String remove(@PathVariable Long id) {
        teacherService.removeTeacher(id);
        return "Teacher deactivated";
    }

    // Restore
    @PutMapping("/teachers/{id}/restore")
    public String restore(@PathVariable Long id) {
        teacherService.restoreTeacher(id);
        return "Teacher restored";
    }
}
