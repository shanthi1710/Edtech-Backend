package com.project.project.service.teacher;

import com.project.project.entity.*;
import com.project.project.exception.AccessViolationException;
import com.project.project.exception.BusinessException;
import com.project.project.exception.InactiveAccountException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.CreateMcqQuestionRequest;
import com.project.project.io.McqQuestionResponse;
import com.project.project.io.UpdateMcqQuestionRequest;
import com.project.project.repository.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class McqQuestionService {

    private final AssignmentRepository assignmentRepository;
    private final McqQuestionRepository mcqRepository;
    private final UserRepository userRepository;
    private final ClassTeacherRepository classTeacherRepository;

    // ADD MCQ QUESTIONS
    public void addMcqQuestion(CreateMcqQuestionRequest request, String teacherEmail) {


        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));


        if (teacher.getRole() != Role.TEACHER) {
            throw new AccessViolationException("Only teachers can add MCQs");
        }

        if (!teacher.isEnabled()) {
            throw new InactiveAccountException("Teacher account is disabled");
        }


        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));


        if (!assignment.isActive()) {
            throw new BusinessException("Assignment is inactive");
        }


        if (assignment.getType() != AssignmentType.MCQ) {
            throw new IllegalArgumentException("Assignment is not MCQ type");
        }


        SchoolClass schoolClass = assignment.getSchoolClass();
        if (!schoolClass.isActive()) {
            throw new BusinessException("Class is inactive");
        }


        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException(
                        "You are not assigned to this class"
                ));

        for (CreateMcqQuestionRequest.McqItem item : request.getQuestions()) {

            McqQuestion mcq = new McqQuestion();
            mcq.setQuestion(item.getQuestion());
            mcq.setOptionA(item.getOptionA());
            mcq.setOptionB(item.getOptionB());
            mcq.setOptionC(item.getOptionC());
            mcq.setOptionD(item.getOptionD());
            mcq.setCorrectOption(item.getCorrectOption());
            mcq.setMarks(item.getMarks());
            mcq.setAssignment(assignment);
            mcq.setActive(true);
            mcqRepository.save(mcq);
        }
    }

    // 🔐 VIEW MCQs (SECURED)
    public List<McqQuestionResponse> getMcqsByAssignment(
            Long assignmentId,
            String teacherEmail
    ) {

        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (!teacher.isEnabled())
            throw new InactiveAccountException("Teacher is disabled");

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (assignment.getType() != AssignmentType.MCQ) {
            throw new BusinessException("This assignment is not an MCQ assignment");
        }

        if (!assignment.isActive())
            throw new BusinessException("Assignment is inactive");

        SchoolClass schoolClass = assignment.getSchoolClass();

        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new AccessViolationException(
                        "You are not assigned to this class"
                ));

        return mcqRepository
                .findByAssignmentAndActiveTrue(assignment)
                .stream()
                .map(q -> new McqQuestionResponse(
                        q.getId(),
                        q.getQuestion(),
                        q.getOptionA(),
                        q.getOptionB(),
                        q.getOptionC(),
                        q.getOptionD(),
                        q.getMarks()
                ))
                .toList();
    }

    @Transactional
    public void updateMcqs(
            Long assignmentId,
            List<UpdateMcqQuestionRequest> requests,
            String teacherEmail
    ) {
        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        // 🔐 Check assignment active
        if (!assignment.isActive()) {
            throw new RuntimeException("Assignment is inactive");
        }

        SchoolClass schoolClass = assignment.getSchoolClass();

        // 🔐 Check teacher owns this class
        classTeacherRepository
                .findByTeacherAndSchoolClassAndActiveTrue(teacher, schoolClass)
                .orElseThrow(() -> new RuntimeException("You do not own this class"));

        // 🔐 Ensure MCQ assignment
        if (assignment.getType() != AssignmentType.MCQ) {
            throw new RuntimeException("Not an MCQ assignment");
        }

        // 🧹 Delete old MCQs
        mcqRepository.deleteByAssignment(assignment);

        // ➕ Insert updated MCQs
        for (UpdateMcqQuestionRequest item : requests) {
            McqQuestion mcq = new McqQuestion();
            mcq.setAssignment(assignment);
            mcq.setQuestion(item.getQuestion());
            mcq.setOptionA(item.getOptionA());
            mcq.setOptionB(item.getOptionB());
            mcq.setOptionC(item.getOptionC());
            mcq.setOptionD(item.getOptionD());
            mcq.setCorrectOption(item.getCorrectOption());
            mcq.setMarks(item.getMarks());

            mcqRepository.save(mcq);
        }
    }


}
