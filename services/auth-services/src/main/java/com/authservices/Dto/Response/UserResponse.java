package com.authservices.Dto.Response;

import com.authservices.Entity.Role;
import com.authservices.Entity.User;
import com.authservices.Enum.USER_ROLE;
import lombok.*;

import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private String userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Boolean isActive;
    private Boolean isVerified;
    private Set<USER_ROLE> roles;

    public static UserResponse convertToUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .isActive(user.getIsActive())
                .isVerified(user.getIsVerified())
                .roles(user.getRoles()
                        .stream()
                        .map(Role::getRole)
                        .collect(Collectors.toSet()))
                .build();
    }
}