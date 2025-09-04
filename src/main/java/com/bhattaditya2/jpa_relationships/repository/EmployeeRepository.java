package com.bhattaditya2.jpa_relationships.repository;

import com.bhattaditya2.jpa_relationships.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDepartmentId(Long departmentId);
}
