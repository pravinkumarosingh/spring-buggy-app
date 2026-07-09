package com.example.buggyapp.controller;

import com.example.buggyapp.entity.Department;
import com.example.buggyapp.service.DepartmentServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// BUG (#18 continued): @CrossOrigin("*") at the controller level, layered on top of the
// already-permissive global CorsConfigurationSource in SecurityConfig - redundant and,
// combined with credentialed requests elsewhere in the app, widens the attack surface
// further instead of scoping CORS down per-endpoint as intended.
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @Autowired
    private DepartmentServiceImpl departmentService;

    @GetMapping
    public List<Department> getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    @GetMapping("/{id}")
    public Department getDepartment(@PathVariable Long id) {
        return departmentService.getDepartmentById(id); // may return null, see service bug
    }

    @GetMapping("/{id}/headcount")
    public int getHeadCount(@PathVariable Long id) {
        return departmentService.getHeadCount(id); // ignores id, see service bug
    }
}
