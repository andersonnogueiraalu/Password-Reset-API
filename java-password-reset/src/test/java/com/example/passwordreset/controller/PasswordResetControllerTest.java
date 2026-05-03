package com.example.passwordreset.controller;

import com.example.passwordreset.dto.ForgotPasswordRequest;
import com.example.passwordreset.dto.ResetPasswordRequest;
import com.example.passwordreset.service.PasswordResetService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.passwordreset.config.SecurityConfig;

@WebMvcTest(PasswordResetController.class)
@Import(SecurityConfig.class)
class PasswordResetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PasswordResetService passwordResetService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void forgotPassword_emailValido_retorna200() throws Exception {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("usuario@exemplo.com");

        doNothing().when(passwordResetService).requestPasswordReset("usuario@exemplo.com");

        mockMvc.perform(post("/api/auth/forgot-password")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void forgotPassword_emailInvalido_retorna400() throws Exception {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("email-invalido");

        mockMvc.perform(post("/api/auth/forgot-password")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void resetPassword_tokenValido_retorna200() throws Exception {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("token-valido-uuid");
        request.setNewPassword("novaSenha123");

        doNothing().when(passwordResetService).resetPassword("token-valido-uuid", "novaSenha123");

        mockMvc.perform(post("/api/auth/reset-password")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void resetPassword_tokenExpirado_retorna400() throws Exception {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("token-expirado");
        request.setNewPassword("novaSenha123");

        doThrow(new IllegalArgumentException("Token expirado"))
            .when(passwordResetService).resetPassword("token-expirado", "novaSenha123");

        mockMvc.perform(post("/api/auth/reset-password")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void validateToken_tokenValido_retorna200() throws Exception {
        org.mockito.Mockito.when(passwordResetService.isTokenValid("token-valido")).thenReturn(true);

        mockMvc.perform(get("/api/auth/validate-token")
                .param("token", "token-valido"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void validateToken_tokenInvalido_retorna400() throws Exception {
        org.mockito.Mockito.when(passwordResetService.isTokenValid("token-invalido")).thenReturn(false);

        mockMvc.perform(get("/api/auth/validate-token")
                .param("token", "token-invalido"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
    }
}
