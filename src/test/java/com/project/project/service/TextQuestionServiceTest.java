package com.project.project.service;

import com.project.project.entity.*;
import com.project.project.exception.AccessViolationException;
import com.project.project.io.CreateTextQuestionRequest;
import com.project.project.repository.*;
import com.project.project.service.teacher.TextQuestionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TextQuestionServiceTest {

    @Mock AssignmentRepository assignmentRepository;
    @Mock TextQuestionRepository textQuestionRepository;
    @Mock UserRepository userRepository;
    @Mock ClassTeacherRepository classTeacherRepository;

    @InjectMocks
    TextQuestionService service;

    @Test
    void teacherCanAddTextQuestion() {

        User teacher = new User();
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        SchoolClass cls = new SchoolClass();
        cls.setActive(true);

        Assignment assignment = new Assignment();
        assignment.setActive(true);
        assignment.setType(AssignmentType.TEXT);
        assignment.setSchoolClass(cls);

        CreateTextQuestionRequest.TextQuestionItem item =
                new CreateTextQuestionRequest.TextQuestionItem();

        item.setQuestion("Explain Java");
        item.setMarks(5);


        CreateTextQuestionRequest req = new CreateTextQuestionRequest(
                1L, List.of(item)
        );

        when(userRepository.findByEmail("t@mail.com"))
                .thenReturn(Optional.of(teacher));
        when(assignmentRepository.findById(1L))
                .thenReturn(Optional.of(assignment));
        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(teacher, cls))
                .thenReturn(Optional.of(new ClassTeacher()));

        service.addTextQuestion(req, "t@mail.com");

        verify(textQuestionRepository, times(1)).save(any(TextQuestion.class));
    }

    @Test
    void rejectIfTeacherNotOwner() {

        User teacher = new User();
        teacher.setRole(Role.TEACHER);
        teacher.setEnabled(true);

        SchoolClass cls = new SchoolClass();
        cls.setActive(true);

        Assignment assignment = new Assignment();
        assignment.setType(AssignmentType.TEXT);
        assignment.setActive(true);
        assignment.setSchoolClass(cls);

        when(userRepository.findByEmail("t@mail.com"))
                .thenReturn(Optional.of(teacher));
        when(assignmentRepository.findById(1L))
                .thenReturn(Optional.of(assignment));
        when(classTeacherRepository.findByTeacherAndSchoolClassAndActiveTrue(teacher, cls))
                .thenReturn(Optional.empty());

        CreateTextQuestionRequest req =
                new CreateTextQuestionRequest(1L, List.of());

        assertThrows(AccessViolationException.class, () ->
                service.addTextQuestion(req, "t@mail.com")
        );
    }
}
