package com.project.project.controller.superteacher;

import com.project.project.io.*;


import com.project.project.service.superteacher.SuperTeacherClassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/super-teacher/classes")
@RequiredArgsConstructor
public class AdminClassController {

    private final SuperTeacherClassService classService;

    //CREATE CLASS
    @PostMapping
    public String createClass(@Valid @RequestBody CreateClassRequest request) {
        classService.createClass(request);
        return "Class created successfully";
    }

    //VIEW ALL CLASSES
    @GetMapping
    public List<ClassResponse> getAllClasses() {
        return classService.getAllClasses();
    }

    @GetMapping("/{classId}")
    public ClassDetailsResponse getClassDetails(@PathVariable Long classId) {
        return classService.getClassDetails(classId);
    }

    //update class
    @PutMapping("/{classId}")
    public String updateClass(@PathVariable Long classId,
                              @RequestBody UpdateClassRequest req) {
        classService.updateClass(classId, req);
        return "Class updated successfully";
    }

    //View class info
    @GetMapping("/{classId}/info")
    public ClassInfoResponse getClassInfo(@PathVariable Long classId) {
        return classService.getClassInfo(classId);
    }

}
