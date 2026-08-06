package com.centralhospital.department.mapper;

import org.springframework.stereotype.Component;

import com.centralhospital.department.dto.DepartmentResponse;
import com.centralhospital.department.entity.Department;

@Component
public class DepartmentMapper {

    public DepartmentResponse toResponse(Department department) {

        if (department == null) {
            return null;
        }

        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getCode(),
                department.getDescription(),
                department.getHeadDoctorId(),
                null,                       // Head Doctor Name
                0,                          // Total Doctors
                0,                          // Total Patients
                department.getLocation(),
                department.getStatus(),
                department.getCreatedAt()
        );
    }
}