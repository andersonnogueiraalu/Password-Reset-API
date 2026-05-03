package com.example.passwordreset.controller;

import com.example.passwordreset.dto.ApiResponse;
import com.example.passwordreset.dto.ForgotPasswordRequest;
import com.example.passwordreset.dto.ResetPasswordRequest;
import com.example.passwordreset.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    @Autowired
    private PasswordResetService passwordResetService;

    /**
     * POST /api/auth/forgot-password
     * Recebe o e-mail do usuário e envia o link de recuperação.
     *
     * Body: { "email": "usuario@exemplo.com" }
     *
     * Sempre retorna 200 OK por segurança, mesmo se o e-mail não existir,
     * para evitar enumeração de usuários.
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordResetService.requestPasswordReset(request.getEmail());

        return ResponseEntity.ok(new ApiResponse(
            true,
            "Se este e-mail estiver cadastrado, você receberá um link de redefinição em breve."
        ));
    }

    /**
     * POST /api/auth/reset-password
     * Recebe o token e a nova senha e redefine a senha do usuário.
     *
     * Body: { "token": "uuid-token", "newPassword": "novaSenha123" }
     */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        try {
            passwordResetService.resetPassword(request.getToken(), request.getNewPassword());
            return ResponseEntity.ok(new ApiResponse(
                true,
                "Senha redefinida com sucesso. Você já pode fazer login com a nova senha."
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    /**
     * GET /api/auth/validate-token?token={token}
     * Verifica se um token de redefinição é válido (para uso pelo frontend).
     */
    @GetMapping("/validate-token")
    public ResponseEntity<ApiResponse> validateToken(@RequestParam String token) {
        boolean valid = passwordResetService.isTokenValid(token);

        if (valid) {
            return ResponseEntity.ok(new ApiResponse(true, "Token válido"));
        } else {
            return ResponseEntity.badRequest().body(
                new ApiResponse(false, "Token inválido ou expirado")
            );
        }
    }
}
