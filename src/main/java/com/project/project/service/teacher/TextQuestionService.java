package com.project.project.service.teacher;

import com.project.project.entity.*;
import com.project.project.exception.AccessViolationException;
import com.project.project.exception.BusinessException;
import com.project.project.exception.InactiveAccountException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.CreateTextQuestionRequest;
import com.project.project.io.TextQuestionResponse;
import com.project.project.io.UpdateTextQuestionRequest;
import com.project.project.repository.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class TextQuestionService {

    private final AssignmentRepository assignmentRepository;
    private final TextQuestionRepository textQuestionRepository;
    private final UserRepository userRepository;
    private final ClassTeacherRepository classTeacherRepository;

    // ADD TEXT QUESTIONS
    public void addTextQuestion(CreateTextQuestionRequest request, String teacherEmail) {


        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (teacher.getRole() != Role.TEACHER)
            throw new AccessViolationException("Only teachers can add text questions");

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher account disabled");


        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.isActive())
            throw new BusinessException("Assignment is inactive");

        if (assignment.getType() != AssignmentType.TEXT)
            throw new IllegalArgumentException("Assignment is not TEXT type");


        SchoolClass schoolClass = assignment.getSchoolClass();
        if (!schoolClass.isActive())
            throw new BusinessException("Class is inactive");


        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException(
                        "You are not assigned to this class"
                ));


        for (CreateTextQuestionRequest.TextQuestionItem item : request.getQuestions()) {

            TextQuestion q = new TextQuestion();
            q.setAssignment(assignment);
            q.setQuestion(item.getQuestion());
            q.setMarks(item.getMarks());
            q.setActive(true);

            textQuestionRepository.save(q);
        }
    }

    //VIEW TEXT QUESTIONS
    public List<TextQuestionResponse> getQuestionsByAssignment(
            Long assignmentId,
            String teacherEmail
    ) {

        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher is disabled");

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (assignment.getType() != AssignmentType.TEXT) {
            throw new BusinessException("This assignment is not a TEXT assignment");
        }

        if (!assignment.isActive())
            throw new BusinessException("Assignment inactive");

        SchoolClass schoolClass = assignment.getSchoolClass();

        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException(
                        "You are not assigned to this class"
                ));

        return textQuestionRepository
                .findByAssignmentAndActiveTrue(assignment)
                .stream()
                .map(q -> new TextQuestionResponse(
                        q.getId(),
                        q.getQuestion(),
                        q.getMarks()
                ))
                .toList();
    }


    public void updateTextQuestions(
            Long assignmentId,
            List<UpdateTextQuestionRequest> requests,
            String teacherEmail
    ) {
        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (!teacher.isEnabled()) {
            throw new RuntimeException("Teacher is inactive");
        }

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!assignment.isActive()) {
            throw new RuntimeException("Assignment is inactive");
        }

        if (assignment.getType() != AssignmentType.TEXT) {
            throw new RuntimeException("Not a TEXT assignment");
        }

        SchoolClass schoolClass = assignment.getSchoolClass();


        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new RuntimeException("You do not own this class"));

        //Remove old questions
        textQuestionRepository.deleteByAssignment(assignment);

        // Insert updated questions
        for (UpdateTextQuestionRequest item : requests) {
            TextQuestion tq = new TextQuestion();
            tq.setAssignment(assignment);
            tq.setQuestion(item.getQuestion());
            tq.setMarks(item.getMarks());

            textQuestionRepository.save(tq);
        }
    }

}
