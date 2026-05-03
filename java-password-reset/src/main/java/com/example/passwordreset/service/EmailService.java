package com.example.passwordreset.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendPasswordResetEmail(String toEmail, String token) {
        String resetLink = frontendUrl + "/redefinir-senha?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Redefinição de Senha");
        message.setText(
            "Olá,\n\n" +
            "Recebemos uma solicitação para redefinir a senha da sua conta.\n\n" +
            "Clique no link abaixo para criar uma nova senha:\n\n" +
            resetLink + "\n\n" +
            "Este link é válido por 1 hora.\n\n" +
            "Se você não solicitou a redefinição de senha, ignore este e-mail. " +
            "Sua senha permanece a mesma.\n\n" +
            "Atenciosamente,\nEquipe de Suporte"
        );

        mailSender.send(message);
    }
}
