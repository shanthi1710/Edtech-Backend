package com.project.project.service.student;

import com.project.project.entity.*;
import com.project.project.exception.BusinessException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.StudentDetailsResponse;
import com.project.project.io.SuperTeacherUpdateStudentRequest;
import com.project.project.io.UpdateStudentRequest;
import com.project.project.repository.SchoolClassRepository;
import com.project.project.repository.StudentClassRepository;
import com.project.project.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {

    private final UserRepository userRepository;
    private final StudentClassRepository studentClassRepository;
    private final SchoolClassRepository schoolClassRepository;

    public StudentDetailsResponse getStudentDetails(Long studentId) {

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessException("User is not a student");
        }

        if (!student.isEnabled()) {
            throw new BusinessException("Student account is deactivated");
        }

        String className = studentClassRepository
                .findByStudentAndActiveTrue(student)
                .map(sc -> sc.getSchoolClass().getName())
                .orElse("Class not assigned yet");

        return new StudentDetailsResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.isEnabled(),
                className
        );
    }

    public void updateBasicInfo(Long studentId, UpdateStudentRequest request) {

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (request.getName() != null) {
            student.setName(request.getName());
        }

        userRepository.save(student);
    }

    // Used by SUPER_TEACHER
    public void updateFullStudent(Long studentId, SuperTeacherUpdateStudentRequest request) {

        User student = getActiveStudent(studentId);

        if (request.getName() != null)
            student.setName(request.getName());

        if (request.getEmail() != null)
            student.setEmail(request.getEmail());

        userRepository.save(student);

        if (request.getClassId() != null) {
            SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

            StudentClass sc = studentClassRepository
                    .findByStudent(student)
                    .orElseGet(() -> {
                        StudentClass newSc = new StudentClass();
                        newSc.setStudent(student);
                        return newSc;
                    });

            sc.setSchoolClass(schoolClass);
            sc.setActive(true);
            studentClassRepository.save(sc);
        }
    }

    // COMMON VALIDATION
    private User getActiveStudent(Long id) {
        User student = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getRole() != Role.STUDENT)
            throw new BusinessException("Not a student");

        if (!student.isEnabled())
            throw new BusinessException("Student is deactivated");

        return student;
    }
}
