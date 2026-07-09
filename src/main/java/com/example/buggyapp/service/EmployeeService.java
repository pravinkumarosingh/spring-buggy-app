package com.example.buggyapp.service;

import com.example.buggyapp.dto.EmployeeDTO;
import com.example.buggyapp.entity.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeService {

    List<Employee> getAllEmployees();

    Employee getEmployeeById(Long id);

    Employee createEmployee(EmployeeDTO dto);

    Employee updateSalaryAndAudit(Long id, Double newSalary);

    Double getTotalSalaryForDepartment(Long departmentId);

    boolean isSameEmployee(Long id, Long otherId);

    List<Employee> searchByName(String name);
}
