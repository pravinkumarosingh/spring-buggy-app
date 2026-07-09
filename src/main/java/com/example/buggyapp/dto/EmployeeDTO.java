package com.example.buggyapp.dto;

import lombok.Data;

@Data
public class EmployeeDTO {

    // BUG (#13): No @NotBlank / @Size validation annotations on any of these fields, and
    // the controller that accepts this DTO (see EmployeeController#createEmployee) does
    // not even annotate the parameter with @Valid. This allows blank names, malformed
    // emails, and negative/null salaries straight through to persistence.
    private String name;

    private String email;

    private Double salary;
}
