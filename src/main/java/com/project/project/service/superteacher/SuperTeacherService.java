package com.project.project.service.superteacher;

import com.project.project.entity.*;
import com.project.project.exception.BusinessException;
import com.project.project.exception.ResourceNotFoundException;
import com.project.project.io.SuperTeacherRequest;
import com.project.project.io.SuperTeacherResponse;
import com.project.project.repository.*;
import com.project.project.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SuperTeacherService {

    private final UserRepository userRepository;
    private final ClassTeacherRepository classTeacherRepository;
    private final StudentClassRepository studentClassRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;




    public void addUser(SuperTeacherRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BusinessException("User already exists");
        }

        if (request.getRole() == Role.SUPER_TEACHER) {
            throw new BusinessException("Cannot create SUPER_TEACHER");
        }


        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setEnabled(true);

        userRepository.save(user);
        emailService.sendNewUserWelcomeMail(user, request.getPassword());

        if (request.getClassId() != null) {

            SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new BusinessException("Class not found"));

            // STUDENT → StudentClass
            if (request.getRole() == Role.STUDENT) {

                StudentClass sc = new StudentClass();
                sc.setStudent(user);
                sc.setSchoolClass(schoolClass);
                sc.setActive(true);

                studentClassRepository.save(sc);
            }

            // TEACHER → ClassTeacher
            else if (request.getRole() == Role.TEACHER) {

                ClassTeacher ct = new ClassTeacher();
                ct.setTeacher(user);
                ct.setSchoolClass(schoolClass);
                ct.setActive(true);

                classTeacherRepository.save(ct);
            }
        }
    }


    // VIEW ALL TEACHERS
    public List<SuperTeacherResponse> getAllTeachers() {

        return userRepository.findAll()
                .stream()
                .filter(this::isActiveTeacher)
                .map(user -> {

                    List<String> classNames =
                            classTeacherRepository
                                    .findByTeacherAndActiveTrue(user)
                                    .stream()
                                    .map(ct -> ct.getSchoolClass().getName())
                                    .toList();

                    return new SuperTeacherResponse(
                            user.getId(),
                            user.getName(),
                            user.getEmail(),
                            user.getRole(),
                            classNames
                    );
                })
                .toList();
    }


    // VIEW STUDENTS BY CLASS
    public List<SuperTeacherResponse> getStudentsByClass(Long classId) {

        SchoolClass schoolClass = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new ResourceNotFoundException("Class not found"));

        return studentClassRepository.findBySchoolClassAndActiveTrue(schoolClass)
                .stream()
                .map(sc -> {
                    User student = sc.getStudent();

                    return new SuperTeacherResponse(
                            student.getId(),
                            student.getName(),
                            student.getEmail(),
                            student.getRole(),
                            List.of(schoolClass.getName())
                    );
                })
                .toList();
    }

    // VIEW ALL STUDENTS WITH CLASS NAME
    public List<SuperTeacherResponse> getAllStudentsWithClass() {

        return studentClassRepository.findAll()
                .stream()
                .filter(StudentClass::isActive)
                .filter(sc -> sc.getStudent().isEnabled())
                .map(sc -> {
                    User student = sc.getStudent();
                    SchoolClass schoolClass = sc.getSchoolClass();

                    return new SuperTeacherResponse(
                            student.getId(),
                            student.getName(),
                            student.getEmail(),
                            student.getRole(),
                            List.of(schoolClass.getName())
                    );
                })
                .toList();
    }

    // VIEW STUDENTS NOT ASSIGNED TO ANY CLASS
    public List<SuperTeacherResponse> getUnassignedStudents() {

        List<User> activeStudents = userRepository.findByRoleAndEnabledTrue(Role.STUDENT);
        List<StudentClass> activeMappings = studentClassRepository.findByActiveTrue();

        List<Long> assignedStudentIds = activeMappings.stream()
                .map(sc -> sc.getStudent().getId())
                .toList();

        return activeStudents.stream()
                .filter(student -> !assignedStudentIds.contains(student.getId()))
                .map(student -> new SuperTeacherResponse(
                        student.getId(),
                        student.getName(),
                        student.getEmail(),
                        student.getRole(),
                        List.of("NOT ASSIGNED")
                ))
                .toList();
    }

    // REMOVE ASSIGNED STUDENT FROM CLASS (SOFT DELETE)
    public void removeStudentFromClass(Long studentId) {

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessException("User is not a student");
        }

        StudentClass studentClass = studentClassRepository
                .findByStudentAndActiveTrue(student)
                .orElseThrow(() -> new BusinessException("Student is not assigned to any class"));

        studentClass.setActive(false);
        studentClassRepository.save(studentClass);
    }


    public void removeStudent(Long studentId) {

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessException("Not a student");
        }

        student.setEnabled(false);
        userRepository.save(student);
    }


    public void restoreStudent(Long studentId) {

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessException("Not a student");
        }

        student.setEnabled(true);
        userRepository.save(student);
    }

    private boolean isActiveTeacher(User user) {
        return user.getRole() == Role.TEACHER && user.isEnabled();
    }
}
