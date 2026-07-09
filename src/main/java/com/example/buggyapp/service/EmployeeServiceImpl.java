package com.example.buggyapp.service;

import com.example.buggyapp.dto.EmployeeDTO;
import com.example.buggyapp.entity.Department;
import com.example.buggyapp.entity.Employee;
import com.example.buggyapp.exception.ResourceNotFoundException;
import com.example.buggyapp.repository.EmployeeRepository;
import com.example.buggyapp.repository.EmployeeSearchDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    // BUG (#2): Field injection via @Autowired instead of constructor injection.
    // Makes the class harder to unit test (can't pass mocks through a constructor),
    // hides mandatory dependencies, and allows the bean to be constructed in a partially
    // wired state.
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeSearchDao employeeSearchDao;

    // BUG (#3): Circular dependency risk - DepartmentServiceImpl also injects
    // EmployeeServiceImpl (see DepartmentServiceImpl). With field injection Spring can
    // sometimes resolve this via lazy proxies, but it is fragile and breaks the moment
    // constructor injection is introduced on either side ("BeanCurrentlyInCreationException").
    @Autowired
    private DepartmentServiceImpl departmentService;

    // BUG (#23): Non-thread-safe mutable static collection used as a shared in-memory
    // cache of "recently accessed employee ids" across ALL requests/threads. Concurrent
    // requests mutating this ArrayList (which is not synchronized and not a
    // CopyOnWriteArrayList/ConcurrentLinkedQueue) can throw ConcurrentModificationException
    // or silently corrupt the list under load.
    private static final List<Long> recentlyViewedIds = new ArrayList<>();

    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public Employee getEmployeeById(Long id) {
        Optional<Employee> result = employeeRepository.findById(id);
        recentlyViewedIds.add(id); // unsynchronized mutation, see BUG #23 above

        // BUG (#22): Optional#get() is called without checking isPresent()/isEmpty() first,
        // and without using orElseThrow(...). If the employee does not exist this throws a
        // raw NoSuchElementException instead of a meaningful 404-mapped exception.
        return result.get();
    }

    @Override
    public Employee createEmployee(EmployeeDTO dto) {
        try {
            Employee employee = new Employee();
            employee.setName(dto.getName());
            employee.setEmail(dto.getEmail());
            employee.setSalary(dto.getSalary());
            return employeeRepository.save(employee);
        } catch (Exception e) {
            // BUG (#14): Overly broad catch(Exception) that swallows ALL failures
            // (validation errors, constraint violations, DB connectivity issues) and
            // returns null instead of rethrowing or wrapping in a meaningful exception.
            // The caller (controller) has no idea the save failed and will NPE later,
            // and the original stack trace/root cause is lost since it is never logged.
            return null;
        }
    }

    @Override
    @Transactional
    public Employee updateSalaryAndAudit(Long id, Double newSalary) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
        employee.setSalary(newSalary);
        employeeRepository.save(employee);

        // BUG (#5): @Transactional self-invocation. auditSalaryChange() below is annotated
        // with @Transactional(propagation = Propagation.REQUIRES_NEW), but because it is
        // called as "this.auditSalaryChange(...)" from within the same class, Spring's
        // proxy-based AOP is bypassed entirely. The new transaction / independent commit
        // that the developer intended NEVER actually happens - it silently runs in the
        // same transaction as the caller.
        this.auditSalaryChange(id, newSalary);

        return employee;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void auditSalaryChange(Long id, Double newSalary) {
        log.info("Audit: employee {} salary changed to {}", id, newSalary);
        // Imagine this writes to a separate audit_log table that should be committed
        // even if the outer transaction later rolls back. Because of BUG #5 above, it won't be.
    }

    @Override
    public Double getTotalSalaryForDepartment(Long departmentId) {
        List<Employee> employees = employeeRepository.findByDepartmentId(departmentId);
        double total = 0;
        for (Employee e : employees) {
            // BUG (#27): Potential NPE - e.getSalary() can be null (salary is not validated
            // as @NotNull anywhere, see EmployeeDTO / Employee bugs), causing unboxing
            // Double -> double to throw NullPointerException for any employee whose salary
            // has not been set yet.
            total += e.getSalary();
        }
        return total;
    }

    @Override
    public boolean isSameEmployee(Long id, Long otherId) {
        // BUG (#21): Using "==" to compare boxed Long objects instead of .equals().
        // Works "by accident" for small cached values (-128 to 127, per the Long
        // autoboxing cache) but returns false for any two distinct Long instances with a
        // larger, equal value - a classic autoboxing pitfall.
        return id == otherId;
    }

    @Override
    public List<Employee> searchByName(String name) {
        return employeeSearchDao.searchByNameUnsafe(name); // see BUG #12 (SQL Injection)
    }
}
