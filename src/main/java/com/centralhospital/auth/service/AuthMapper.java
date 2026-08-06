package com.centralhospital.auth.service;

import org.springframework.stereotype.Component;

import com.centralhospital.auth.dto.RoleResponse;
import com.centralhospital.auth.dto.UserResponse;
import com.centralhospital.auth.entity.Role;
import com.centralhospital.auth.entity.User;

@Component
public class AuthMapper {
	public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getPhone(),
                user.getAvatarUrl(), toRoleResponse(user.getRole()), user.getDepartment(),
                user.isActive(), user.getLastLoginAt(), user.getCreatedAt()
        );
    }

    public RoleResponse toRoleResponse(Role role) {
        return new RoleResponse(role.getId(), role.getName(), role.getDescription(), role.getPermissionList());
    }
}
