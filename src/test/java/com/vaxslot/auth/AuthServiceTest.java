package com.vaxslot.auth;

import com.vaxslot.auth.dto.AuthResponse;
import com.vaxslot.auth.dto.LoginRequest;
import com.vaxslot.auth.dto.RegisterRequest;
import com.vaxslot.exception.DuplicateResourceException;
import com.vaxslot.user.Role;
import com.vaxslot.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
public class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Should successfully register new patient and return JWT tokens")
    void testRegister_Success() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("john.doe@example.com");
        request.setPassword("Password123!");
        request.setFullName("John Doe");
        request.setDocumentType("NID");
        request.setDocumentNumber("NID-99887766");
        request.setDob(LocalDate.of(1995, 5, 15));
        request.setGender("MALE");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        assertEquals("john.doe@example.com", response.getEmail());
        assertEquals(Role.ROLE_PATIENT, response.getRole());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException on duplicate email registration")
    void testRegister_DuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("duplicate@example.com");
        request.setPassword("Password123!");
        request.setFullName("User 1");
        request.setDocumentType("NID");
        request.setDocumentNumber("NID-1111");
        request.setDob(LocalDate.of(1990, 1, 1));
        request.setGender("MALE");

        authService.register(request);

        RegisterRequest duplicateReq = new RegisterRequest();
        duplicateReq.setEmail("duplicate@example.com");
        duplicateReq.setPassword("Password123!");
        duplicateReq.setFullName("User 2");
        duplicateReq.setDocumentType("NID");
        duplicateReq.setDocumentNumber("NID-2222");
        duplicateReq.setDob(LocalDate.of(1992, 2, 2));
        duplicateReq.setGender("FEMALE");

        assertThrows(DuplicateResourceException.class, () -> authService.register(duplicateReq));
    }

    @Test
    @DisplayName("Should successfully login user with valid credentials")
    void testLogin_Success() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("alice@example.com");
        request.setPassword("SecurePass123");
        request.setFullName("Alice Smith");
        request.setDocumentType("NID");
        request.setDocumentNumber("NID-3333");
        request.setDob(LocalDate.of(1998, 8, 8));
        request.setGender("FEMALE");

        authService.register(request);

        LoginRequest loginReq = new LoginRequest();
        loginReq.setEmail("alice@example.com");
        loginReq.setPassword("SecurePass123");

        AuthResponse response = authService.login(loginReq);

        assertNotNull(response.getAccessToken());
        assertEquals("alice@example.com", response.getEmail());
    }
}
