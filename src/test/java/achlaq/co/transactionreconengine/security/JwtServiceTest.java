package achlaq.co.transactionreconengine.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "");
        ReflectionTestUtils.setField(jwtService, "expiration", 60000L);
        jwtService.initKey();
    }

    @Test
    void generateAndValidateToken_ValidSubject_Succeeds() {
        String token = jwtService.generateToken("antam-reviewer");

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("antam-reviewer", jwtService.extractUsername(token));
    }

    @Test
    void isTokenValid_TamperedToken_ReturnsFalse() {
        String token = jwtService.generateToken("antam-reviewer");
        String tampered = token + "x";

        assertFalse(jwtService.isTokenValid(tampered));
    }

    @Test
    void isTokenValid_ExpiredToken_ReturnsFalse() {
        ReflectionTestUtils.setField(jwtService, "expiration", -1000L);
        String expiredToken = jwtService.generateToken("antam-reviewer");

        assertFalse(jwtService.isTokenValid(expiredToken));
    }
}
