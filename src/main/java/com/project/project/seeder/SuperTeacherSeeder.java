package com.project.project.seeder;

import com.project.project.entity.Role;
import com.project.project.entity.User;
import com.project.project.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
//@Profile("dev")
@RequiredArgsConstructor
public class SuperTeacherSeeder {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedTeacher(UserRepository userRepository) {

        return args -> {

            String teacherEmail = "nikhilkolte58@gmail.com";

            if (userRepository.findByEmail(teacherEmail).isEmpty()) {

                User teacher = new User();
                teacher.setName("Nikhil Kolte");
                teacher.setEmail(teacherEmail);
                teacher.setPassword(passwordEncoder.encode("Nikhil@1234"));
                teacher.setRole(Role.SUPER_TEACHER);
                teacher.setEnabled(true);

                userRepository.save(teacher);

                System.out.println("Teacher seeded successfully");
            } else {
                System.out.println("Teacher already exists");
            }
        };
    }
}
