package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.hotel.lake.entity.User;
import ru.hotel.lake.repository.UserRepository;

import java.util.Collection;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));

        System.out.println("=== Загрузка пользователя ===");
        System.out.println("Имя пользователя: " + username);
        System.out.println("Роль: " + user.getRole());
        System.out.println("Активен: " + user.getEnabled());
        System.out.println("Пароль (первые 20 символов): " + (user.getPassword() != null ? user.getPassword().substring(0, Math.min(20, user.getPassword().length())) : "null"));
        System.out.println("Авторитеты: ROLE_" + user.getRole());

        Collection<? extends GrantedAuthority> authorities = getAuthorities(user.getRole());
        System.out.println("Созданные авторитеты: " + authorities);

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getEnabled(),
                true, true, true,
                authorities
        );
    }

    private Collection<? extends GrantedAuthority> getAuthorities(String role) {
        String authority = "ROLE_" + role;
        System.out.println("Создание авторитета: " + authority);
        return Collections.singletonList(new SimpleGrantedAuthority(authority));
    }
}

