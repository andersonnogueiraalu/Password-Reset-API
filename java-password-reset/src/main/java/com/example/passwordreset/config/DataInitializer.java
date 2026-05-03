package com.example.passwordreset.config;

import com.example.passwordreset.model.User;
import com.example.passwordreset.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(new User(
                "Usuário Exemplo",
                "usuario@exemplo.com",
                passwordEncoder.encode("senha123")
            ));
            System.out.println("Usuário de exemplo criado: usuario@exemplo.com");
        }
    }
}
