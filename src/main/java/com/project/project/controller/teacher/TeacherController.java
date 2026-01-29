package com.project.project.controller.teacher;

import com.project.project.io.StudentResponse;
import com.project.project.io.TeacherDetailsResponse;
import com.project.project.service.teacher.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('TEACHER','SUPER_TEACHER')")
public class TeacherController {

    private final TeacherService teacherService;

    // 🔹 Logged-in teacher profile
    @GetMapping("/me")
    public TeacherDetailsResponse myProfile(Authentication auth) {

        String email = auth.getName();
        return teacherService.getTeacherByEmail(email);
    }

    @GetMapping("/classes/{classId}/students")
    public List<StudentResponse> getStudentsOfMyClass(
            @PathVariable Long classId,
            Principal principal
    ) {
        return teacherService.getStudentsOfMyClass(
                classId,
                principal.getName()
        );
    }
}
