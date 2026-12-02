package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.dto.RegisterForm;
import com.propertyflow.propertyflow.model.Role;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(normalize(email));
    }

    public User register(RegisterForm form) {
        User user = new User();
        user.setFullName(form.getFullName().trim());
        user.setEmail(normalize(form.getEmail()));
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.AGENT);
        user.setActive(false);
        return userRepository.save(user);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}