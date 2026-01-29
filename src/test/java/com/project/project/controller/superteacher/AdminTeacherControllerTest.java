package com.project.project.controller.superteacher;
import static org.junit.jupiter.api.Assertions.*;

import com.project.project.TestDatabaseCleaner;
import com.project.project.entity.*;
import com.project.project.repository.*;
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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminTeacherControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired ClassTeacherRepository classTeacherRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired StudentClassRepository studentClassRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;

    @Autowired
    TestDatabaseCleaner cleaner;

    String token;
    Long teacherId;

    @BeforeEach
    void setup() {

        cleaner.clear();

        User admin = new User();
        admin.setName("Admin");
        admin.setEmail("admin@mail.com");
        admin.setPassword(encoder.encode("123"));
        admin.setRole(Role.SUPER_TEACHER);
        admin.setEnabled(true);
        userRepository.save(admin);

        token = jwtUtil.generateToken("admin@mail.com");

        User teacher = new User();
        teacher.setName("Mr John");
        teacher.setEmail("t@mail.com");
        teacher.setPassword(encoder.encode("123"));
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        userRepository.save(teacher);

        teacherId = teacher.getId();
    }

    @Test
    void superTeacherCanViewTeachers() throws Exception {
        mockMvc.perform(get("/api/super-teacher/teachers")
                        .header("Authorization","Bearer "+token))
                .andExpect(status().isOk());
    }

    @Test
    void superTeacherCanDeactivateTeacher() throws Exception {
        mockMvc.perform(delete("/api/super-teacher/teachers/" + teacherId)
                        .header("Authorization","Bearer "+token))
                .andExpect(status().isOk());

        assertFalse(userRepository.findById(teacherId).get().isEnabled());
    }

    @Test
    void superTeacherCanRestoreTeacher() throws Exception {
        User teacher = userRepository.findById(teacherId).get();
        teacher.setEnabled(false);
        userRepository.save(teacher);

        mockMvc.perform(put("/api/super-teacher/teachers/" + teacherId + "/restore")
                        .header("Authorization","Bearer "+token))
                .andExpect(status().isOk());

        assertTrue(userRepository.findById(teacherId).get().isEnabled());
    }

    @Test
    void superTeacherCanUpdateTeacher() throws Exception {
        String json = """
                {
                  "name": "New Name"
                }
                """;

        mockMvc.perform(put("/api/super-teacher/teachers/" + teacherId)
                        .contentType("application/json")
                        .content(json)
                        .header("Authorization","Bearer "+token))
                .andExpect(status().isOk());
    }
}
