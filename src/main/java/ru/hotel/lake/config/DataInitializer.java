package ru.hotel.lake.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.hotel.lake.entity.User;
import ru.hotel.lake.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Создаем или обновляем администратора
        userRepository.findByUsername("admin").ifPresentOrElse(
            existingAdmin -> {
                // Всегда обновляем пароль для гарантии правильного хеша
                String newPasswordHash = passwordEncoder.encode("admin");
                existingAdmin.setPassword(newPasswordHash);
                existingAdmin.setRole("ADMIN");
                existingAdmin.setEnabled(true);
                userRepository.save(existingAdmin);
                System.out.println("Пароль администратора обновлен: admin/admin");
                System.out.println("Новый хеш пароля: " + newPasswordHash);
            },
            () -> {
                // Создаем нового администратора
                String passwordHash = passwordEncoder.encode("admin");
                User admin = User.builder()
                        .username("admin")
                        .password(passwordHash)
                        .email("admin@hotel.lake")
                        .role("ADMIN")
                        .enabled(true)
                        .build();
                userRepository.save(admin);
                System.out.println("Администратор создан: admin/admin");
                System.out.println("Хеш пароля: " + passwordHash);
            }
        );
    }
}

