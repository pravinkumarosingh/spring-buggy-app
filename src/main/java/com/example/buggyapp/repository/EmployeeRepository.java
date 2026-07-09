package com.example.buggyapp.repository;

import com.example.buggyapp.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Plain, safe finder - fine.
    List<Employee> findByDepartmentId(Long departmentId);
}
