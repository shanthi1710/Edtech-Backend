package com.project.project.service.superteacher;

import com.project.project.entity.SchoolClass;
import com.project.project.exception.BusinessException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.*;
import com.project.project.repository.ClassTeacherRepository;
import com.project.project.repository.SchoolClassRepository;
import com.project.project.repository.StudentClassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SuperTeacherClassService {

    private final SchoolClassRepository classRepository;
    private final ClassTeacherRepository classTeacherRepository;
    private final StudentClassRepository studentClassRepository;

    // CREATE CLASS
    public void createClass(CreateClassRequest request) {

        if (classRepository.findByName(request.getName()).isPresent()) {
            throw new BusinessException("Class already exists");
        }

        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setName(request.getName());
        schoolClass.setDescription(request.getDescription());

        classRepository.save(schoolClass);
    }

    // VIEW ALL CLASSES
    public List<ClassResponse> getAllClasses() {

        List<SchoolClass> classes = classRepository.findAll();

        if (classes.isEmpty()) {
            throw new ResourceNotFoundException("No classes found");
        }

        return classes.stream()
                .map(c -> new ClassResponse(
                        c.getId(),
                        c.getName(),
                        c.getDescription()
                ))
                .toList();
    }

    // VIEW CLASS DETAILS (teachers + students)
    public ClassDetailsResponse getClassDetails(Long classId) {

        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        List<TeacherResponse> teachers =
                classTeacherRepository.findBySchoolClassAndActiveTrue(schoolClass)
                        .stream()
                        .map(ct -> new TeacherResponse(
                                ct.getTeacher().getId(),
                                ct.getTeacher().getName(),
                                ct.getTeacher().getEmail()
                        ))
                        .toList();

        List<StudentResponse> students =
                studentClassRepository.findBySchoolClassAndActiveTrue(schoolClass)
                        .stream()
                        .map(sc -> new StudentResponse(
                                sc.getStudent().getId(),
                                sc.getStudent().getName(),
                                sc.getStudent().getEmail()
                        ))
                        .toList();

        return new ClassDetailsResponse(
                schoolClass.getId(),
                schoolClass.getName(),
                schoolClass.getDescription(),
                teachers,
                students
        );
    }

    // UPDATE CLASS
    public void updateClass(Long classId, UpdateClassRequest req) {

        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        if (req.getName() != null)
            schoolClass.setName(req.getName());

        if (req.getDescription() != null)
            schoolClass.setDescription(req.getDescription());

        classRepository.save(schoolClass);
    }

    // VIEW CLASS INFO
    public ClassInfoResponse getClassInfo(Long classId) {

        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        return new ClassInfoResponse(
                schoolClass.getId(),
                schoolClass.getName(),
                schoolClass.getDescription(),
                schoolClass.isActive()
        );
    }
}
