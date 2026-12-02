package com.example.mediaportal.unit.controller;

import com.example.mediaportal.controller.AuthController;
import com.example.mediaportal.dto.AuthResponse;
import com.example.mediaportal.dto.LoginRequest;
import com.example.mediaportal.dto.RegisterRequest;
import com.example.mediaportal.dto.RegisterResponse;
import com.example.mediaportal.service.AuthService;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthControllerTest {
    @Test
    void registerReturnsCreatedUser() {
        var service = mock(AuthService.class);
        var request = new RegisterRequest("editor", "password123");
        var expected = new RegisterResponse(UUID.randomUUID(), "editor");
        when(service.register(request)).thenReturn(expected);

        var response = new AuthController(service).register(request);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(expected);
    }

    @Test
    void loginReturnsToken() {
        var service = mock(AuthService.class);
        var request = new LoginRequest("editor", "password123");
        var expected = new AuthResponse("token", "Bearer");
        when(service.login(request)).thenReturn(expected);

        assertThat(new AuthController(service).login(request)).isEqualTo(expected);
    }
}
