package com.example.buggyapp.repository;

import com.example.buggyapp.entity.Employee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EmployeeSearchDao {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * BUG (#12) - SEVERE SECURITY BUG: SQL Injection.
     * The "name" parameter is concatenated directly into the native SQL string instead of
     * being passed as a bind parameter. An attacker can pass a value like:
     *   ' OR '1'='1
     * or a value containing a UNION SELECT to exfiltrate data from other tables.
     *
     * Fix: use entityManager.createNativeQuery(sql).setParameter(1, name) with "?1" in
     * the SQL, or better, use a derived/JPQL query via Spring Data.
     */
    @SuppressWarnings("unchecked")
    public List<Employee> searchByNameUnsafe(String name) {
        String sql = "SELECT * FROM employees WHERE name LIKE '%" + name + "%'";
        Query query = entityManager.createNativeQuery(sql, Employee.class);
        return query.getResultList();
    }
}
