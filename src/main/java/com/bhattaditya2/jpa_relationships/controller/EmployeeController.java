package com.bhattaditya2.jpa_relationships.controller;

import com.bhattaditya2.jpa_relationships.dto.EmployeeCreateRequest;
import com.bhattaditya2.jpa_relationships.dto.EmployeeResponse;
import com.bhattaditya2.jpa_relationships.entity.Department;
import com.bhattaditya2.jpa_relationships.entity.Employee;
import com.bhattaditya2.jpa_relationships.exception.DepartmentNotFoundException;
import com.bhattaditya2.jpa_relationships.repository.DepartmentRepository;
import com.bhattaditya2.jpa_relationships.repository.EmployeeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/employees")
public class EmployeeController {
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeController(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody EmployeeCreateRequest request){
        Department department = departmentRepository.findById(request.deptId())
                .orElse(null);

        if (department == null) {
            return ResponseEntity.badRequest().body("Invalid DeptId");
        }

        // build employee object
        var employee = Employee.builder()
                .name(request.name())
                .department(department)
                .build();
        employeeRepository.save(employee);
        return ResponseEntity.created(URI.create("/employees/" + employee.getId()))
                .body(new EmployeeResponse(employee.getId(), employee.getName(), employee.getDepartment().getName()));
    }

    @GetMapping
    public List<EmployeeResponse> all(){
        return employeeRepository.findAll()
                .stream().map(emp ->
                        new EmployeeResponse(emp.getId(), emp.getName(),emp.getDepartment().getName())
                ).toList();
    }

    @GetMapping("/by-department/{deptId}")
    public List<EmployeeResponse> byDepartment(@PathVariable Long deptId){
        Department department = departmentRepository.findById(deptId)
                .orElseThrow(() -> new DepartmentNotFoundException(deptId));

        return employeeRepository.findByDepartmentId(deptId).stream()
                .map(emp -> new EmployeeResponse(
                        emp.getId(),
                        emp.getName(),
                        department.getName()
                ))
                .toList();
    }


    @PutMapping("/{empId}/move/{newDeptId}")
    public ResponseEntity<?> move(@PathVariable Long empId, @PathVariable Long newDeptId){
        Employee employee = employeeRepository.findById(empId).orElse(null);
        Department newDepartment = departmentRepository.findById(newDeptId).orElse(null);

        if (employee == null) {
            return ResponseEntity.badRequest().body("Employee not Found");
        }

        if (newDepartment == null) {
            return ResponseEntity.badRequest().body("New Department not Found");
        }

        employee.setDepartment(newDepartment);
        employeeRepository.save(employee);
        EmployeeResponse response = new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                newDepartment.getName()
        );

        return ResponseEntity.ok(response);
    }

}
