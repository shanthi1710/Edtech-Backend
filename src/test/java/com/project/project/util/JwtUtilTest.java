package com.project.project.util;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class JwtUtilTest {

    @Autowired
    JwtUtil jwtUtil;

    @Test
    void shouldGenerateAndValidateToken() {
        String token = jwtUtil.generateToken("john@mail.com");

        assertTrue(jwtUtil.validateToken(token));
        assertEquals("john@mail.com", jwtUtil.extractEmail(token));
    }
}
