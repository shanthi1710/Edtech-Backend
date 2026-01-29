package com.project.project.controller.superteacher;

import com.project.project.TestDatabaseCleaner;
import com.project.project.entity.*;
import com.project.project.repository.ClassTeacherRepository;
import com.project.project.repository.SchoolClassRepository;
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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminTeacherAssignClassControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired ClassTeacherRepository classTeacherRepository;

    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;

    @Autowired
    TestDatabaseCleaner cleaner;

    String token;
    Long teacherId;
    Long classId;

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

        SchoolClass c = new SchoolClass();
        c.setName("Java");
        c.setDescription("Java Class");
        classRepository.save(c);
        classId = c.getId();
    }

    @Test
    void superTeacherCanAssignTeacherToClass() throws Exception {
        String json = """
                {
                  "classId": %d,
                  "teacherId": %d
                }
                """.formatted(classId, teacherId);

        mockMvc.perform(post("/api/super-teacher/class-teachers")
                        .contentType("application/json")
                        .content(json)
                        .header("Authorization","Bearer "+token))
                .andExpect(status().isOk());
    }

    @Test
    void superTeacherCanViewTeachersOfClass() throws Exception {
        // assign first
        ClassTeacher ct = new ClassTeacher();
        ct.setTeacher(userRepository.findById(teacherId).get());
        ct.setSchoolClass(classRepository.findById(classId).get());
        ct.setActive(true);
        classTeacherRepository.save(ct);

        mockMvc.perform(get("/api/super-teacher/class-teachers/class/" + classId + "/teachers")
                        .header("Authorization","Bearer "+token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("t@mail.com"));
    }
}
