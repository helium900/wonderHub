package com.wonderlink.services;

import com.wonderlink.dto.RegistrationForm;
import com.wonderlink.entities.TravellerProfile;
import com.wonderlink.entities.User;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.exceptions.NotFoundException;
import com.wonderlink.repositories.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@Validated
@Transactional
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder passwords;

    public UserService(UserRepository users, PasswordEncoder passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    public User register(@Valid RegistrationForm form) {
        String email = form.getEmail().strip().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new BusinessException("An account with this email already exists.");
        }

        // BCrypt's length limit is in bytes. Some characters use more than one byte.
        if (form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("Password must fit within 72 UTF-8 bytes. Try fewer characters.");
        }
        User user = new User();
        user.setName(form.getName().strip());
        user.setEmail(email);
        user.setPassword(passwords.encode(form.getPassword()));
        TravellerProfile profile = new TravellerProfile();
        profile.setUser(user);
        user.setProfile(profile);
        // The database UNIQUE constraint also protects simultaneous registrations.
        return users.saveAndFlush(user);
    }

    @Transactional(readOnly = true)
    public User byEmail(String email) {
        return users.findByEmail(email.strip().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new NotFoundException("Traveller not found."));
    }

    @Transactional(readOnly = true)
    public User byId(Long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("Traveller not found."));
    }
}
