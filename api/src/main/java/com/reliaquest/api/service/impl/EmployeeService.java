package com.reliaquest.api.service.impl;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.model.MockEmployeeDTO;
import com.reliaquest.api.service.IEmployeeService;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService implements IEmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    @Autowired
    private EmployeeApiClient employeeApiClient;

    @Override
    public List<MockEmployeeDTO> getAllEmployees() {
        logger.info("Fetching all employees");
        List<MockEmployeeDTO> employees = employeeApiClient.getAllEmployees();
        logger.debug("Total employees fetched: {}", employees.size());
        return employees;
    }

    @Override
    public List<MockEmployeeDTO> getEmployeesByNameSearch(String searchString) {
        logger.info("Searching employees with name containing: {}", searchString);
        List<MockEmployeeDTO> allEmployees = getAllEmployees();
        List<MockEmployeeDTO> filteredEmployees = allEmployees.stream()
                .filter(employee -> employee.getEmployeeName().toLowerCase().contains(searchString.toLowerCase()))
                .collect(Collectors.toList());
        logger.debug("Employees found matching '{}': {}", searchString, filteredEmployees.size());
        return filteredEmployees;
    }

    @Override
    public MockEmployeeDTO getEmployeeById(String id) {
        logger.info("Fetching employee by ID: {}", id);
        MockEmployeeDTO employee = employeeApiClient.getEmployeeById(id);
        logger.debug("Employee fetched: {}", employee);
        return employee;
    }

    @Override
    public Integer getHighestSalaryOfEmployees() {
        logger.info("Fetching highest salary among employees");
        List<MockEmployeeDTO> allEmployees = getAllEmployees();
        int highestSalary = allEmployees.stream()
                .mapToInt(MockEmployeeDTO::getEmployeeSalary)
                .max()
                .orElse(0);
        logger.debug("Highest salary found: {}", highestSalary);
        return highestSalary;
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        logger.info("Fetching top 10 highest earning employee names");
        List<MockEmployeeDTO> allEmployees = getAllEmployees();
        List<String> topTenNames = allEmployees.stream()
                .sorted((e1, e2) -> Integer.compare(e2.getEmployeeSalary(), e1.getEmployeeSalary()))
                .limit(10)
                .map(MockEmployeeDTO::getEmployeeName)
                .collect(Collectors.toList());
        logger.debug("Top 10 highest earning employee names: {}", topTenNames);
        return topTenNames;
    }

    @Override
    public MockEmployeeDTO createEmployee(EmployeeInput employeeInput) {
        logger.info("Creating a new employee");
        MockEmployeeDTO createdEmployee = employeeApiClient.createEmployee(employeeInput);
        logger.debug("Employee created: {}", createdEmployee);
        return createdEmployee;
    }

    @Override
    public String deleteEmployeeById(String id) {
        logger.info("Deleting employee with id: {}", id);
        Boolean isDeleted = employeeApiClient.deleteEmployeeById(id);

        if (Boolean.TRUE.equals(isDeleted)) {
            String successMessage = "Employee with id " + id + " deleted successfully.";
            logger.info(successMessage);
            return successMessage;
        }
        String errorMessage = "Employee with name '" + id + "' not found";
        logger.error(errorMessage);
        throw new RuntimeException(errorMessage);
    }
}
