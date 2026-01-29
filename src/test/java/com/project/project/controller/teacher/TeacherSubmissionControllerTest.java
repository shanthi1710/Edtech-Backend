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
class TeacherSubmissionControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired ClassTeacherRepository classTeacherRepository;
    @Autowired StudentClassRepository studentClassRepository;
    @Autowired TextAnswerRepository textAnswerRepository;
    @Autowired McqAnswerRepository mcqAnswerRepository;
    @Autowired TextQuestionRepository textQuestionRepository;
    @Autowired McqQuestionRepository mcqQuestionRepository;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwtUtil;
    @Autowired TestDatabaseCleaner cleaner;

    String token;
    Long assignmentId;
    Long studentId;

    @BeforeEach
    void setup() {
        cleaner.clear();

        // 👨‍🏫 Teacher
        User teacher = new User();
        teacher.setName("Teacher");
        teacher.setEmail("t@mail.com");
        teacher.setPassword(encoder.encode("123"));
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);
        userRepository.save(teacher);

        token = jwtUtil.generateToken("t@mail.com");

        // 👨‍🎓 Student
        User student = new User();
        student.setName("Alice");
        student.setEmail("s@mail.com");
        student.setPassword(encoder.encode("123"));
        student.setRole(Role.STUDENT);
        student.setEnabled(true);
        userRepository.save(student);
        studentId = student.getId();

        // 🏫 Class
        SchoolClass cls = new SchoolClass();
        cls.setName("10th");
        cls.setActive(true);
        classRepository.save(cls);

        // Teacher → Class
        ClassTeacher ct = new ClassTeacher();
        ct.setTeacher(teacher);
        ct.setSchoolClass(cls);
        ct.setActive(true);
        classTeacherRepository.save(ct);

        // Student → Class
        StudentClass sc = new StudentClass();
        sc.setStudent(student);
        sc.setSchoolClass(cls);
        sc.setActive(true);
        studentClassRepository.save(sc);

        // 📝 Assignment
        Assignment assignment = new Assignment();
        assignment.setTitle("Mixed Test");
        assignment.setType(AssignmentType.MCQ);
        assignment.setSchoolClass(cls);
        assignment.setCreatedBy(teacher);
        assignment.setActive(true);
        assignmentRepository.save(assignment);
        assignmentId = assignment.getId();

        // TEXT Question
        TextQuestion tq = new TextQuestion();
        tq.setQuestion("Explain Java");
        tq.setMarks(5);
        tq.setAssignment(assignment);
        tq = textQuestionRepository.save(tq);

        // MCQ Question
        McqQuestion mq = new McqQuestion();
        mq.setQuestion("2+2?");
        mq.setOptionA("1");
        mq.setOptionB("4");
        mq.setOptionC("3");
        mq.setOptionD("5");
        mq.setCorrectOption("B");
        mq.setMarks(5);
        mq.setAssignment(assignment);
        mq = mcqQuestionRepository.save(mq);


        // TEXT Answer
        TextAnswer ta = new TextAnswer();
        ta.setQuestion(tq);
        ta.setStudent(student);
        ta.setAnswer("OOP language");
        ta.setMarksObtained(4);
        ta.setEvaluated(true);
        textAnswerRepository.save(ta);

        // MCQ Answer
        McqAnswer ma = new McqAnswer();
        ma.setQuestion(mq);
        ma.setStudent(student);
        ma.setSelectedOption("B");
        ma.setCorrect(true);
        ma.setMarksObtained(5);
        mcqAnswerRepository.save(ma);
    }

    @Test
    void teacherCanViewAssignmentSubmissions() throws Exception {

        mockMvc.perform(get("/api/teacher/assignments/" + assignmentId + "/submissions")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Alice"))
                .andExpect(jsonPath("$[0].totalMarksObtained").value(9))
                .andExpect(jsonPath("$[0].submitted").value(true));
    }

}
