package com.centralhospital.department.dto;

import java.time.Instant;
import java.util.UUID;

/** Mirrors the frontend's Department model, including the two computed aggregate fields. */
public record DepartmentResponse(
        UUID id,
        String name,
        String code,
        String description,
        UUID headDoctorId,
        String headDoctorName,
        int totalDoctors,
        int totalPatients,
        String location,
        String status,
        Instant createdAt
) {}
