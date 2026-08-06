package com.centralhospital.department.repository;

import com.centralhospital.department.entity.Department;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    boolean existsByCode(String code);

    @Query("""
        SELECT d FROM Department d
        WHERE (:search IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :search, '%'))
                              OR LOWER(d.code) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Department> search(@Param("search") String search, Pageable pageable);
}
