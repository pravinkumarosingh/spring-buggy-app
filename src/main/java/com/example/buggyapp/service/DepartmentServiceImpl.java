package com.example.buggyapp.service;

import com.example.buggyapp.entity.Department;
import com.example.buggyapp.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentServiceImpl {

    @Autowired
    private DepartmentRepository departmentRepository;

    // BUG (#3): Completes the circular dependency: DepartmentServiceImpl needs
    // EmployeeServiceImpl (e.g. to compute headcount) and EmployeeServiceImpl needs
    // DepartmentServiceImpl. Because both use field injection, Spring can sometimes still
    // start up (it resolves the cycle by injecting an early/raw reference), masking a
    // design problem that will blow up as soon as either bean is refactored to use
    // constructor injection ("The dependencies of some of the beans in the application
    // context form a cycle").
    @Autowired
    private EmployeeServiceImpl employeeService;

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id).orElse(null);
        // Note: returning null here (instead of throwing ResourceNotFoundException) is
        // consistent with, and contributes to, BUG #22/#28-style NPE risk in callers.
    }

    public int getHeadCount(Long departmentId) {
        return employeeService.getAllEmployees().size(); // ignores departmentId - logic bug
        // BUG (#28, related): This ignores the departmentId parameter entirely and returns
        // the total employee count across ALL departments instead of just this one -
        // an easy-to-miss "off by design" logic bug that only shows up with real data.
    }
}
