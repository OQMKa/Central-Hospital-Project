package com.centralhospital.department.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** Mirrors the frontend's DepartmentFormValue — used for both create and update. */
public record DepartmentRequest(
        @NotBlank String name,
        @NotBlank @Size(max = 20) String code,
        String description,
        UUID headDoctorId,
        @NotBlank String location
) {}
