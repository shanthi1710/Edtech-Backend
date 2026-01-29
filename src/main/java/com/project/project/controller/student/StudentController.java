package com.project.project.controller.student;

import com.project.project.entity.User;
import com.project.project.io.StudentDetailsResponse;
import com.project.project.io.UpdateStudentRequest;
import com.project.project.repository.UserRepository;
import com.project.project.service.student.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final UserRepository userRepository;

    @GetMapping("/me")
    public StudentDetailsResponse myProfile(Authentication authentication) {

        String email = authentication.getName();

        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return studentService.getStudentDetails(student.getId());
    }

//    @GetMapping("/dashboard")
//    public String studentDashboard() {
//        return "Welcome Student ";
//    }

    @PutMapping("/me")
    public String updateMyProfile(Authentication auth,
                                  @RequestBody UpdateStudentRequest req) {

        String email = auth.getName();
        User me = userRepository.findByEmail(email).orElseThrow();

        studentService.updateBasicInfo(me.getId(), req);
        return "Profile updated";
    }

}
