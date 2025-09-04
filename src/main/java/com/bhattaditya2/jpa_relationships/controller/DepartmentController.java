package com.bhattaditya2.jpa_relationships.controller;

import com.bhattaditya2.jpa_relationships.dto.DepartmentCreateRequest;
import com.bhattaditya2.jpa_relationships.dto.DepartmentResponse;
import com.bhattaditya2.jpa_relationships.dto.DepartmentWithEmployeesResponse;
import com.bhattaditya2.jpa_relationships.dto.EmployeeSummary;
import com.bhattaditya2.jpa_relationships.entity.Department;
import com.bhattaditya2.jpa_relationships.exception.DepartmentNotFoundException;
import com.bhattaditya2.jpa_relationships.repository.DepartmentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/departments")
public class DepartmentController {
    private final DepartmentRepository departmentRepository;

    public DepartmentController(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @PostMapping
    public ResponseEntity<DepartmentResponse> create(@RequestBody DepartmentCreateRequest request){
        var department = Department.builder().name(request.name()).build();
        departmentRepository.save(department);
        return ResponseEntity.created(URI.create("/departments/" + department.getId()))
                .body(new DepartmentResponse(department.getId(), department.getName()));
    }

    @GetMapping
    public List<DepartmentResponse> all(){
        return departmentRepository.findAll()
                .stream().map(dep -> new DepartmentResponse(dep.getId(), dep.getName())).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse> getById(@PathVariable Long id) {
        return departmentRepository.findById(id)
                .map(dep -> ResponseEntity.ok(new DepartmentResponse(dep.getId(), dep.getName())))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/with-employees")
    public ResponseEntity<?> byIdWithEmployees(@PathVariable Long id) {
//        Department department = departmentRepository.findById(id)
//                .orElseThrow(() -> new DepartmentNotFoundException(id));

        // avoid LazyInitializationException if transaction session is closed
        // JOIN FETCH - load Department and its Employees in one query
        Department department = departmentRepository.findByIdWithEmployees(id)
                .orElseThrow(() -> new DepartmentNotFoundException(id));

        DepartmentWithEmployeesResponse response = new DepartmentWithEmployeesResponse(
                department.getId(),
                department.getName(),
                department.getEmployees().stream()
                        .map(emp -> new EmployeeSummary(emp.getId(), emp.getName()))
                        .toList()
        );

        return ResponseEntity.ok(response);
    }
}
