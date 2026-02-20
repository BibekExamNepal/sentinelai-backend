package com.authservices.Services.Impl;

import com.authservices.Dto.Request.RegisterRequest;
import com.authservices.Dto.Response.UserResponse;
import com.authservices.Entity.Role;
import com.authservices.Entity.User;
import com.authservices.Enum.USER_ROLE;
import com.authservices.Repository.RoleRepository;
import com.authservices.Repository.UserRepository;
import com.authservices.Services.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;


    private final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            logger.error("User already exists with email: {}", request.getEmail());
            throw new RuntimeException("User already exists");
        }

        Role viewerRole = roleRepository.findByRole(USER_ROLE.VIEWER)
                .orElseThrow(() -> new RuntimeException("Default role not found"));

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(viewerRole));
        userRepository.save(user);
    }

    @Override
    public UserResponse getUserByIdentifier(String identifier) {
        StringUtils.hasText(identifier);
        User user = userRepository.findByEmail(identifier)
                .or(() -> userRepository.findByUsername(identifier))
                .or(() -> userRepository.findByUserId(identifier))
                .orElseThrow(() -> new RuntimeException("User not found"));

        return UserResponse.convertToUserResponse(user);
    }


}
