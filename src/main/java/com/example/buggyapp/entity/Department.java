package com.example.buggyapp.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departments")
@Data
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // BUG (#9): CascadeType.ALL + orphanRemoval = true on a OneToMany that is used purely
    // for reads in the reporting screens. Any time an Employee is removed from this list
    // in memory (e.g. while building a DTO / filtering) and the Department is saved,
    // Hibernate will DELETE that employee row from the database. This has caused
    // accidental data loss in production-style scenarios.
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Employee> employees = new ArrayList<>();

    // BUG (#10 - related): There is no bidirectional consistency helper (addEmployee/
    // removeEmployee) here, so callers routinely set employee.setDepartment(dept) directly
    // without adding to this collection (or vice versa), leaving the two sides of the
    // relationship out of sync within the same persistence context.
}
