package com.project.project.service.superteacher;

import com.project.project.entity.*;
import com.project.project.exception.BusinessException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.StudentResponse;
import com.project.project.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SuperTeacherStudentAssignmentService {

    private final SchoolClassRepository classRepository;
    private final UserRepository userRepository;
    private final StudentClassRepository studentClassRepository;

    // ADD STUDENT TO CLASS
    public void assignStudentToClass(Long classId, Long studentId) {

        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessException("User is not a student");
        }

        //Check ACTIVE student
        if (studentClassRepository.findByStudentAndActiveTrue(student).isPresent()) {
            throw new BusinessException("Student already assigned to a class");
        }

        // Check INACTIVE student(soft deleted)
        StudentClass mapping = studentClassRepository.findByStudent(student)
                .orElse(new StudentClass());

        mapping.setStudent(student);
        mapping.setSchoolClass(schoolClass);
        mapping.setActive(true);

        studentClassRepository.save(mapping);
    }

    // VIEW STUDENTS OF A CLASS
    public List<StudentResponse> getStudentsOfClass(Long classId) {

        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        return studentClassRepository.findBySchoolClass(schoolClass)
                .stream()
                .map(sc -> new StudentResponse(
                        sc.getStudent().getId(),
                        sc.getStudent().getName(),
                        sc.getStudent().getEmail()
                ))
                .toList();
    }
}
