package com.centralhospital.department.service;

import com.centralhospital.common.exception.DuplicateResourceException;
import com.centralhospital.common.exception.ResourceNotFoundException;
import com.centralhospital.common.util.PageableUtil;
import com.centralhospital.department.dto.DepartmentRequest;
import com.centralhospital.department.dto.DepartmentResponse;
import com.centralhospital.department.entity.Department;
import com.centralhospital.department.mapper.DepartmentMapper;
import com.centralhospital.department.repository.DepartmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    // TODO: inject DoctorRepository + PatientRepository once those modules exist,
    // and use them in enrich() below to populate headDoctorName/totalDoctors/totalPatients.

    public DepartmentService(DepartmentRepository departmentRepository, DepartmentMapper departmentMapper) {
        this.departmentRepository = departmentRepository;
        this.departmentMapper = departmentMapper;
    }

    public Page<DepartmentResponse> list(int page, int size, String search, String sortBy, String sortDir) {
        Page<Department> result = departmentRepository.search(
                (search == null || search.isBlank()) ? null : search,
                PageableUtil.build(page, size, sortBy, sortDir)
        );
        return result.map(this::enrich);
    }

    public DepartmentResponse getById(UUID id) {
        return enrich(findEntity(id));
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("A department with code '" + request.code() + "' already exists", "DUPLICATE_DEPARTMENT_CODE");
        }
//        Department department = Department.builder()
//                .name(request.name())
//                .code(request.code())
//                .description(request.description())
//                .headDoctorId(request.headDoctorId())
//                .location(request.location())
//                .status("ACTIVE")
//                .build();
        Department department = new Department();

        department.setName(request.name());
        department.setCode(request.code());
        department.setDescription(request.description());
        department.setHeadDoctorId(request.headDoctorId());
        department.setLocation(request.location());
        department.setStatus("ACTIVE");
        return enrich(departmentRepository.save(department));
    }

    @Transactional
    public DepartmentResponse update(UUID id, DepartmentRequest request) {
        Department department = findEntity(id);
        department.setName(request.name());
        department.setCode(request.code());
        department.setDescription(request.description());
        department.setHeadDoctorId(request.headDoctorId());
        department.setLocation(request.location());
        return enrich(departmentRepository.save(department));
    }

    @Transactional
    public void delete(UUID id) {
        Department department = findEntity(id);
        departmentRepository.delete(department);
    }

    private Department findEntity(UUID id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found", "DEPARTMENT_NOT_FOUND"));
    }

    /** Fills the computed fields the mapper deliberately leaves blank. Returns 0/null until Doctor/Patient exist. */
    private DepartmentResponse enrich(Department department) {
        DepartmentResponse base = departmentMapper.toResponse(department);
        return new DepartmentResponse(
                base.id(), base.name(), base.code(), base.description(), base.headDoctorId(),
                null,   // TODO: doctorRepository.findById(headDoctorId) -> full name
                0,      // TODO: doctorRepository.countByDepartmentId(department.getId())
                0,      // TODO: patientRepository.countByAssignedDoctor_DepartmentId(department.getId())
                base.location(), base.status(), base.createdAt()
        );
    }
}
