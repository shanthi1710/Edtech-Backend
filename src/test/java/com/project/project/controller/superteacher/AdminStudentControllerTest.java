package com.project.project.controller.superteacher;

import com.project.project.TestDatabaseCleaner;
import com.project.project.entity.Role;
import com.project.project.entity.User;
import com.project.project.repository.StudentClassRepository;
import com.project.project.repository.UserRepository;
import com.project.project.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminStudentControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtil jwtUtil;

    String superTeacherToken;
    Long studentId;
    @Autowired
    TestDatabaseCleaner cleaner;

    @BeforeEach
    void setup() {

        cleaner.clear();

        // --- SUPER TEACHER ---
        User admin = new User();
        admin.setName("Admin");
        admin.setEmail("admin@mail.com");
        admin.setPassword(encoder.encode("123"));   // 🔥 MUST set password
        admin.setRole(Role.SUPER_TEACHER);
        admin.setEnabled(true);
        userRepository.save(admin);

        superTeacherToken = jwtUtil.generateToken("admin@mail.com");

        // --- STUDENT ---
        User student = new User();
        student.setName("John");
        student.setEmail("s@mail.com");
        student.setPassword(encoder.encode("123"));   // 🔥 MUST set password
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        userRepository.save(student);

        studentId = student.getId();
    }

    @Test
    void superTeacherCanGetStudent() throws Exception {
        mockMvc.perform(get("/api/super-teacher/students/" + studentId)
                        .header("Authorization", "Bearer " + superTeacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("s@mail.com"));
    }

    @Test
    void superTeacherCanDisableStudent() throws Exception {
        mockMvc.perform(delete("/api/super-teacher/students/" + studentId)
                        .header("Authorization", "Bearer " + superTeacherToken))
                .andExpect(status().isOk());

        assertFalse(userRepository.findById(studentId).get().isEnabled());
    }

    @Test
    void studentCannotAccessSuperTeacherApis() throws Exception {

        User normalStudent = new User();
        normalStudent.setName("Student");
        normalStudent.setEmail("x@mail.com");
        normalStudent.setPassword(encoder.encode("123"));   // 🔥 REQUIRED
        normalStudent.setRole(Role.STUDENT);
        normalStudent.setEnabled(true);
        userRepository.save(normalStudent);

        String studentToken = jwtUtil.generateToken("x@mail.com");

        mockMvc.perform(get("/api/super-teacher/students-with-class")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }
}
