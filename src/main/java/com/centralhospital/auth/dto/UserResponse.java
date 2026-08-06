package com.centralhospital.auth.dto;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(UUID id,
	    String firstName,
	    String lastName,
	    String email,
	    String phone,
	    String avatarUrl,
	    RoleResponse role,
	    String department,
	    boolean isActive,
	    Instant lastLoginAt,
	    Instant createdAt) {
	
}
