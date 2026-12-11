
package com.reddragon.ca01.service;

import com.reddragon.ca01.dto.RegistrationForm;
import com.reddragon.ca01.entity.AppUser;
import com.reddragon.ca01.entity.UserRole;
import com.reddragon.ca01.repository.AppUserRepository;

import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService implements UserDetailsService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final Logger logger =
            LoggerFactory.getLogger(UserService.class);

    public UserService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerUser(RegistrationForm form) {

        String email = form.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {

            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        if (!form.getPassword().equals(
                form.getConfirmPassword())) {

            throw new IllegalArgumentException(
                    "Passwords do not match.");
        }

        if (form.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "Password exceeds the supported byte length.");
        }

        AppUser user = new AppUser();

        user.setFullName(form.getFullName().trim());
        user.setEmail(email);

        user.setPasswordHash(
                passwordEncoder.encode(form.getPassword()));

        user.setRole(UserRole.CUSTOMER);

        userRepository.save(user);
        logger.info(
                "New customer account registered: ID={}",
                user.getUserId());
    }

    public AppUser getUserByEmail(String email) {

        return userRepository.findByEmail(
                        email.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Account not found."));
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        AppUser user = getUserByEmail(email);

        return User.builder()
                .username(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}
