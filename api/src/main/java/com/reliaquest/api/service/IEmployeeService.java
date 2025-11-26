package com.reliaquest.api.service;

import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.model.MockEmployeeDTO;
import java.util.List;

public interface IEmployeeService {
    List<MockEmployeeDTO> getAllEmployees();

    List<MockEmployeeDTO> getEmployeesByNameSearch(String searchString);

    MockEmployeeDTO getEmployeeById(String id);

    Integer getHighestSalaryOfEmployees();

    List<String> getTopTenHighestEarningEmployeeNames();

    MockEmployeeDTO createEmployee(EmployeeInput employeeInput);

    String deleteEmployeeById(String id);
}
