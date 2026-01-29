package com.project.project.service;

import com.project.project.entity.SchoolClass;
import com.project.project.io.CreateClassRequest;
import com.project.project.io.UpdateClassRequest;
import com.project.project.repository.ClassTeacherRepository;
import com.project.project.repository.SchoolClassRepository;
import com.project.project.repository.StudentClassRepository;
import com.project.project.service.superteacher.SuperTeacherClassService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
class SuperTeacherClassServiceTest {

    @Mock
    SchoolClassRepository classRepository;

    @Mock
    ClassTeacherRepository classTeacherRepository;

    @Mock
    StudentClassRepository studentClassRepository;

    @InjectMocks
    SuperTeacherClassService service;

    @Test
    void shouldCreateClass() {
        CreateClassRequest req = new CreateClassRequest();
        req.setName("Java");
        req.setDescription("Java Batch");

        when(classRepository.findByName("Java"))
                .thenReturn(Optional.empty());

        service.createClass(req);

        verify(classRepository).save(any(SchoolClass.class));
    }

    @Test
    void shouldNotCreateDuplicateClass() {
        CreateClassRequest req = new CreateClassRequest();
        req.setName("Java");

        when(classRepository.findByName("Java"))
                .thenReturn(Optional.of(new SchoolClass()));

        assertThrows(RuntimeException.class,
                () -> service.createClass(req));
    }

    @Test
    void shouldUpdateClass() {
        SchoolClass cls = new SchoolClass();
        cls.setName("Old");

        when(classRepository.findById(1L))
                .thenReturn(Optional.of(cls));

        UpdateClassRequest req = new UpdateClassRequest();
        req.setName("New");

        service.updateClass(1L, req);

        assertEquals("New", cls.getName());
        verify(classRepository).save(cls);
    }

    @Test
    void shouldThrowIfClassNotFound() {
        when(classRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> service.updateClass(1L, new UpdateClassRequest()));
    }
}
