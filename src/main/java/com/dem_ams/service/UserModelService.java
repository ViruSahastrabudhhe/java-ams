package com.dem_ams.service;

import com.dem_ams.exception.ResourceNotFoundException;
import com.dem_ams.model.*;
import com.dem_ams.repository.UserModelRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserModelService {
    private final UserModelRepository userModelRepository;
    private final PasswordEncoder encoder;

    // used by Admin for User Management twin
    public UserModelService(
            UserModelRepository userModelRepository,
            PasswordEncoder encoder) {
        this.userModelRepository = userModelRepository;
        this.encoder = encoder;
    }

    public UserModel getUserModelForUser(Long id, CustomUserDetails principal) {
        if (principal.isAdmin()) {
            return getUserModelById(id);
        }

        return getUserModelByUserId(principal.getUser().getId());
    }

    public UserModel getUserModelByUsername(String username) {
        return userModelRepository.findByUsername(username).orElseThrow(() -> new BadCredentialsException("Bad credentials."));
    }

    private UserModel getUserModelByUserId(Long userId) {
        return userModelRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Could not find user with id", String.valueOf(userId)));
    }

    private UserModel getUserModelById(Long id) {
        return userModelRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Could not find user with id", String.valueOf(id)));
    }

    public void updateUserModel(UserModel userModelToUpdate, UserModel userModelRequest) {
        userModelToUpdate.setEmail(userModelRequest.getEmail());
        userModelToUpdate.setUsername(userModelRequest.getUsername());
        String hashedPassword = encoder.encode(userModelRequest.getPassword());
        userModelToUpdate.setPassword(hashedPassword);
        userModelRepository.saveAndFlush(userModelToUpdate);
    }
}
