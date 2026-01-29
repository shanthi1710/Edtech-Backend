package com.project.project.controller.teacher;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TeacherControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired StudentClassRepository studentClassRepository;
    @Autowired ClassTeacherRepository classTeacherRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;

    @Autowired
    TestDatabaseCleaner cleaner;

    String token;
    Long classId;

    @BeforeEach
    void setup() {

        cleaner.clear();

        // 👨‍🏫 Teacher
        User teacher = new User();
        teacher.setName("Mr John");
        teacher.setEmail("teacher@mail.com");
        teacher.setPassword(encoder.encode("123"));
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        userRepository.save(teacher);

        token = jwtUtil.generateToken("teacher@mail.com");

        // 🏫 Class
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setName("10th A");
        schoolClass.setActive(true);
        classRepository.save(schoolClass);
        classId = schoolClass.getId();

        // 👨‍🏫 Teacher assigned to class
        ClassTeacher ct = new ClassTeacher();
        ct.setTeacher(teacher);
        ct.setSchoolClass(schoolClass);
        ct.setActive(true);
        classTeacherRepository.save(ct);

        // 👩‍🎓 Student
        User student = new User();
        student.setName("Alice");
        student.setEmail("student@mail.com");
        student.setPassword(encoder.encode("123"));
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        userRepository.save(student);

        // Student in class
        StudentClass sc = new StudentClass();
        sc.setStudent(student);
        sc.setSchoolClass(schoolClass);
        sc.setActive(true);
        studentClassRepository.save(sc);
    }

    @Test
    void teacherCanViewOwnProfile() throws Exception {

        mockMvc.perform(get("/api/teacher/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("teacher@mail.com"))
                .andExpect(jsonPath("$.name").value("Mr John"));
    }

    @Test
    void teacherCanViewStudentsOfHisClass() throws Exception {

        mockMvc.perform(get("/api/teacher/classes/" + classId + "/students")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alice"))
                .andExpect(jsonPath("$[0].email").value("student@mail.com"));
    }
}
