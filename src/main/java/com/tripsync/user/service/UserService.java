package com.tripsync.user.service;

import com.tripsync.user.dto.ChangePasswordRequest;
import com.tripsync.user.dto.RegisterRequest;
import com.tripsync.user.dto.UpdateUserRequest;
import com.tripsync.user.dto.UserResponse;
import com.tripsync.user.entity.AccountStatus;
import com.tripsync.user.entity.Role;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse register(RegisterRequest request) {

        String email = request.email().trim();
        if(userRepository.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setStatus(AccountStatus.ACTIVE);

        User savedUser = userRepository.save(user);
        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getStatus()
        );
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
            return  userRepository.findAll()
                    .stream()
                    .map(user-> new UserResponse(
                            user.getId(),
                            user.getFullName(),
                            user.getEmail(),
                            user.getRole(),
                            user.getStatus())).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }

    @Transactional
    public void deleteUser(Long id){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if(user.getRole().equals(Role.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin account cannot be deleted through this endpoint.");
        }
        userRepository.delete(user);
    }

    public void changePassword(String email,ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if(user.getStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Account is not active.");
        }

        if(!passwordEncoder.matches(request.currentPassword(),user.getPassword())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Current password is incorrect.");
        }
        if(passwordEncoder.matches(request.newPassword(),user.getPassword())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New password is must be different from current password.");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));

        userRepository.save(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        String email = request.email().trim();
        userRepository.findByEmail(email)
                .filter(exist-> !exist.getId().equals(id))
                .ifPresent(exist -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
                });

        user.setFullName(request.fullName().trim());
        user.setEmail(email.trim());

        User savedUser = userRepository.save(user);
        return toUserResponse(savedUser);
    }

    public UserResponse updateUserStatus(Long id, AccountStatus status){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if(user.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Admin account status cannot be changed through this endpoint.");
        }

        user.setStatus(status);
        userRepository.save(user);
        return toUserResponse(user);
    }


    @Transactional
    public void resetPassword(Long id, String newPassword){

        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));


        if(user.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin password cannot be changed through this endpoint.");
        }

        if(passwordEncoder.matches(newPassword,user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New password must be different from current password.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }
}
