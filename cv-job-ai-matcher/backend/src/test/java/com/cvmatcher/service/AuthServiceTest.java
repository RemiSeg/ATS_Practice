package com.cvmatcher.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.cvmatcher.dto.request.LoginRequest;
import com.cvmatcher.dto.request.RegisterRequest;
import com.cvmatcher.enums.UserRole;
import com.cvmatcher.exception.BadRequestException;
import com.cvmatcher.exception.UnauthorizedException;
import com.cvmatcher.model.User;
import com.cvmatcher.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
 @Mock UserRepository repo; @Mock PasswordEncoder encoder; @InjectMocks AuthService service;
 @Test void registerCreatesUser(){ when(repo.existsByUsername("u")).thenReturn(false); when(encoder.encode("p")).thenReturn("h"); User u=new User();u.setId(1L);u.setUsername("u");u.setRole(UserRole.USER); when(repo.save(any())).thenReturn(u); assertEquals("u", service.register(new RegisterRequest("u","p",UserRole.USER)).username()); }
 @Test void duplicateThrows(){ when(repo.existsByUsername("u")).thenReturn(true); assertThrows(BadRequestException.class,()->service.register(new RegisterRequest("u","p",UserRole.USER))); }
 @Test void loginSuccess(){ User u=new User();u.setId(1L);u.setUsername("u");u.setPasswordHash("h");u.setRole(UserRole.USER); when(repo.findByUsername("u")).thenReturn(Optional.of(u)); when(encoder.matches("p","h")).thenReturn(true); assertEquals("Login successful", service.login(new LoginRequest("u","p")).message()); }
 @Test void loginWrongPass(){ User u=new User();u.setPasswordHash("h"); when(repo.findByUsername("u")).thenReturn(Optional.of(u)); when(encoder.matches("x","h")).thenReturn(false); assertThrows(UnauthorizedException.class,()->service.login(new LoginRequest("u","x"))); }
}
