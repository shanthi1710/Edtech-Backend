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

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AssignmentControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired ClassTeacherRepository classTeacherRepository;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;
    @Autowired TestDatabaseCleaner cleaner;

    String token;
    Long classId;
    User teacher;

    @BeforeEach
    void setup() {

        cleaner.clear();


        teacher = new User();
        teacher.setName("Teacher");
        teacher.setEmail("t@mail.com");
        teacher.setPassword(encoder.encode("123"));
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        userRepository.save(teacher);

        token = jwtUtil.generateToken("t@mail.com");


        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setName("Class 10");
        schoolClass.setActive(true);
        classRepository.save(schoolClass);
        classId = schoolClass.getId();


        ClassTeacher ct = new ClassTeacher();
        ct.setTeacher(teacher);
        ct.setSchoolClass(schoolClass);
        ct.setActive(true);
        classTeacherRepository.save(ct);
    }

    @Test
    void teacherCanCreateAssignment() throws Exception {

        String json = """
            {
              "title": "Math Test",
              "type": "MCQ",
              "dueDate": "%s",
              "classId": %d
            }
        """.formatted(LocalDateTime.now(), classId);

        mockMvc.perform(post("/api/teacher/assignments")
                        .contentType("application/json")
                        .content(json)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void teacherCanViewAssignmentsOfClass() throws Exception {


        Assignment assignment = new Assignment();
        assignment.setTitle("Math");
        assignment.setType(AssignmentType.MCQ);
        assignment.setSchoolClass(
                classRepository.findById(classId).get()
        );
        assignment.setCreatedBy(teacher);
        assignment.setActive(true);

        assignmentRepository.save(assignment);

        mockMvc.perform(get("/api/teacher/assignments/class/" + classId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
