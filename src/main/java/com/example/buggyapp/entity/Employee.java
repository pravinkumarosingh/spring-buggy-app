package com.example.buggyapp.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "employees")
@Data // BUG (#11): Lombok @Data auto-generates equals()/hashCode() using ALL fields,
      // including the mutable @ManyToOne "department" field and the auto-generated "id".
      // This causes broken behavior in Sets/Maps before the entity is persisted (id is null,
      // so two different transient employees are "equal"), and can trigger extra queries
      // when hashCode() cascades into the lazy department association.
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String email;

    private Double salary;

    // BUG (#26): java.util.Date used instead of java.time.LocalDate / Instant.
    // Leads to timezone-dependent bugs and is mutable (not thread safe to share/return).
    private LocalDateTime joiningDate;

    @ManyToOne(fetch = FetchType.EAGER) // BUG (#7): EAGER fetch on a to-one/collection heavy
    // relationship. When listing employees, this causes an N+1 query problem: one query for
    // employees, then one additional query per employee to fetch its department.
    @JoinColumn(name = "department_id")
    private Department department;

    // Getter kept for use in controller/service where lazy-loaded collections are
    // accessed after the persistence context has been closed (see EmployeeController).
}
