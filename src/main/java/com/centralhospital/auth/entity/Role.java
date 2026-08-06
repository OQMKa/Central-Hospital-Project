package com.centralhospital.auth.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true, length = 30)
    private String name; // ADMIN, DOCTOR, NURSE, RECEPTIONIST, PHARMACIST, LAB_TECHNICIAN, BILLING_STAFF

    private String description;

    @Column(length = 1000)
    private String permissions; // comma-separated, e.g. "patients:read,patients:write"
    
    

    public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getPermissions() {
		return permissions;
	}

	public void setPermissions(String permissions) {
		this.permissions = permissions;
	}

	public void setName(String name) {
		this.name = name;
	}

	/** Convenience accessor — splits the stored CSV into a List<String> for DTO mapping. */
    @Transient
    public List<String> getPermissionList() {
        if (permissions == null || permissions.isBlank()) return List.of();
        return Arrays.asList(permissions.split(","));
    }

	public String getName() {
		// TODO Auto-generated method stub
		return name;
	}
}

