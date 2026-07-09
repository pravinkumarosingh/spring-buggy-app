package com.example.buggyapp.controller;

import com.example.buggyapp.config.NotificationService;
import com.example.buggyapp.dto.EmployeeDTO;
import com.example.buggyapp.entity.Employee;
import com.example.buggyapp.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

    // BUG (#2 continued): Field injection again at the controller layer.
    @Autowired
    private EmployeeService employeeService;

    // BUG (#3b continued): Autowiring an interface that has two competing bean
    // definitions (see AppConfig) with no @Qualifier - this line by itself will make the
    // whole Spring context fail to start with NoUniqueBeanDefinitionException.
    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployee(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);

        // BUG (#8): LazyInitializationException risk. employee.getDepartment() (or any
        // lazy collection reached from it) may be accessed here, well after the service
        // method returned and the persistence context/session has been closed, since
        // there is no @Transactional boundary wrapping this controller method and no
        // DTO projection was used to eagerly pull what's needed while the session was open.
        if (employee != null && employee.getDepartment() != null) {
            log.info("Employee {} belongs to department {}", employee.getName(),
                    employee.getDepartment().getName());
        }

        // BUG (#15): Wrong HTTP status code. When the employee does not exist,
        // employeeService.getEmployeeById(id) actually throws (see BUG #22), but even
        // ignoring that, this code returns HTTP 200 OK with a null body instead of
        // HTTP 404 Not Found, which is what REST clients expect for a missing resource.
        return ResponseEntity.ok(employee);
    }

    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody EmployeeDTO dto) {
        // BUG (#13 continued): Missing @Valid on the @RequestBody parameter above means
        // bean-validation annotations on EmployeeDTO (even if added later) will never be
        // enforced here - invalid payloads sail straight through to the service/DB layer.

        // BUG (#25): Logging sensitive/PII data. Logging the full DTO (which could easily
        // grow to include a password/SSN-like field down the line, and already includes
        // email/salary) at INFO level is a data-exposure bug - this ends up in centralized
        // log aggregators that many more people can read than should see raw PII.
        log.info("Creating employee with data: {}", dto);

        Employee created = employeeService.createEmployee(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Employee>> search(@RequestParam String name) {
        return ResponseEntity.ok(employeeService.searchByName(name)); // see BUG #12
    }

    @GetMapping("/page")
    public ResponseEntity<List<Employee>> getEmployeesPage(@RequestParam(defaultValue = "1") int page,
                                                            @RequestParam(defaultValue = "10") int size) {
        // BUG (#28): Off-by-one pagination bug. Spring Data's PageRequest.of(page, size)
        // expects a ZERO-based page index, but this endpoint takes "page" directly from
        // the client where callers naturally pass 1 for "the first page". Passing page=1
        // here actually returns the SECOND page of results, and page=0 (which a confused
        // client might try) throws IllegalArgumentException.
        Pageable pageable = PageRequest.of(page, size);
        // (Repository call omitted here for brevity in this excerpt - the bug is in how
        // "page" is used to build the Pageable.)
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }
}
