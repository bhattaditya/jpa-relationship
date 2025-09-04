package com.bhattaditya2.jpa_relationships.dto;

import java.util.List;

public record DepartmentWithEmployeesResponse(
        Long id,
        String name,
        List<EmployeeSummary> employees
) { }