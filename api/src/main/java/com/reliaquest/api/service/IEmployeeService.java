package com.reliaquest.api.service;

import java.util.List;
import java.util.Map;

public interface IEmployeeService {
    List<Map<String, Object>> getAllEmployees();
    List<Map<String, Object>> getEmployeesByNameSearch(String searchString);
    Map<String, Object> getEmployeeById(String id);
    Integer getHighestSalaryOfEmployees();
    List<String> getTopTenHighestEarningEmployeeNames();
    Map<String, Object> createEmployee(Object employeeInput);
    String deleteEmployeeByName(String name);
}
