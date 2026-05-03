package com.example.passwordreset.service;

import com.example.passwordreset.model.PasswordResetToken;
import com.example.passwordreset.model.User;
import com.example.passwordreset.repository.PasswordResetTokenRepository;
import com.example.passwordreset.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Solicita a redefinição de senha para o e-mail informado.
     * Por segurança, sempre retorna sucesso mesmo que o e-mail não exista.
     */
    @Transactional
    public void requestPasswordReset(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            return;
        }

        User user = userOptional.get();

        tokenRepository.deleteByUser(user);

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken(token, user);
        tokenRepository.save(resetToken);

        emailService.sendPasswordResetEmail(email, token);
    }

    /**
     * Valida o token e redefine a senha do usuário.
     */
    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
            .orElseThrow(() -> new IllegalArgumentException("Token inválido ou não encontrado"));

        if (resetToken.isExpired()) {
            throw new IllegalArgumentException("Token expirado. Solicite um novo link de redefinição");
        }

        if (resetToken.isUsed()) {
            throw new IllegalArgumentException("Token já utilizado. Solicite um novo link de redefinição");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }

    /**
     * Verifica se um token é válido (para validação no frontend).
     */
    public boolean isTokenValid(String token) {
        return tokenRepository.findByToken(token)
            .map(t -> !t.isExpired() && !t.isUsed())
            .orElse(false);
    }
}
