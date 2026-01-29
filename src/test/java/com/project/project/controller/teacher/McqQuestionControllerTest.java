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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class McqQuestionControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired ClassTeacherRepository classTeacherRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;
    @Autowired
    TestDatabaseCleaner cleaner;

    String token;
    Long assignmentId;

    @BeforeEach
    void setup() {
        cleaner.clear();

        User teacher = new User();
        teacher.setName("Teacher");
        teacher.setEmail("t@mail.com");
        teacher.setPassword(encoder.encode("123"));
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        userRepository.save(teacher);

        token = jwtUtil.generateToken("t@mail.com");

        SchoolClass cls = new SchoolClass();
        cls.setName("10th");
        cls.setActive(true);
        classRepository.save(cls);

        ClassTeacher ct = new ClassTeacher();
        ct.setTeacher(teacher);
        ct.setSchoolClass(cls);
        ct.setActive(true);
        classTeacherRepository.save(ct);

        Assignment a = new Assignment();
        a.setTitle("MCQ Test");
        a.setType(AssignmentType.MCQ);
        a.setSchoolClass(cls);
        a.setCreatedBy(teacher);
        a.setActive(true);
        assignmentRepository.save(a);

        assignmentId = a.getId();
    }

    @Test
    void teacherCanAddMcqs() throws Exception {
        String json = """
        {
          "assignmentId": %d,
          "questions": [
            {
              "question": "2+2?",
              "optionA": "1",
              "optionB": "4",
              "optionC": "3",
              "optionD": "5",
              "correctOption": "B",
              "marks": 1
            }
          ]
        }
        """.formatted(assignmentId);

        mockMvc.perform(post("/api/teacher/mcq")
                        .contentType("application/json")
                        .content(json)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void teacherCanViewMcqs() throws Exception {
        teacherCanAddMcqs();

        mockMvc.perform(get("/api/teacher/mcq/assignment/" + assignmentId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].question").value("2+2?"));
    }
}

