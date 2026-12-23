package com.tripsync.user.service;

import com.tripsync.user.entity.AccountStatus;
import com.tripsync.user.entity.Role;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AdminBootstrapService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void createInitialAdmin(String email, String password, String fullName) {

        if(email == null || email.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Admin email is required");
        }

        if(password == null || password.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Admin password is required");
        }

        if(fullName == null || fullName.isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Admin full name is required");
        }

        String normalizedEmail = email.trim().toLowerCase();
        var existingUser = userRepository.findByEmail(normalizedEmail);

        if(existingUser.isPresent()){
            if(existingUser.get().getRole() != Role.ADMIN){
                throw  new IllegalStateException("Email already belongs to a non-admin account, No changes were made.");
            }
        }

        User admin = new User();
        admin.setFullName(fullName);
        admin.setEmail(normalizedEmail);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setStatus(AccountStatus.ACTIVE);

        userRepository.save(admin);

    }

}
