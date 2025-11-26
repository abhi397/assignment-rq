package com.reliaquest.api.service.impl;

import com.reliaquest.api.service.IEmployeeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmployeeService implements IEmployeeService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${mock.api.base-url:http://localhost:8112/api/v1/employee}")
    private String baseUrl;

    public List<Map<String, Object>> getAllEmployees() {
        Map<String, Object> response = restTemplate.getForObject(baseUrl, Map.class);
        return (List<Map<String, Object>>) response.get("data");
    }

    public List<Map<String, Object>> getEmployeesByNameSearch(String searchString) {
        List<Map<String, Object>> allEmployees = getAllEmployees();
        return allEmployees.stream()
                .filter(employee -> employee.get("employee_name").toString().toLowerCase().contains(searchString.toLowerCase()))
                .collect(Collectors.toList());
    }

    public Map<String, Object> getEmployeeById(String id) {
        String url = baseUrl + "/" + id;
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        return (Map<String, Object>) response.get("data");
    }

    public Integer getHighestSalaryOfEmployees() {
        List<Map<String, Object>> allEmployees = getAllEmployees();
        return allEmployees.stream()
                .mapToInt(employee -> (int) employee.get("employee_salary"))
                .max()
                .orElse(0);
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        List<Map<String, Object>> allEmployees = getAllEmployees();
        return allEmployees.stream()
                .sorted((e1, e2) -> Integer.compare((int) e2.get("employee_salary"), (int) e1.get("employee_salary")))
                .limit(10)
                .map(employee -> employee.get("employee_name").toString())
                .collect(Collectors.toList());
    }

    public Map<String, Object> createEmployee(Object employeeInput) {
        return (Map<String, Object>) restTemplate.postForObject(baseUrl, employeeInput, Map.class).get("data");
    }

    public String deleteEmployeeByName(String name) {
        String url = baseUrl;
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", name);

        Map<String, Object> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                new HttpEntity<>(requestBody),
                Map.class
        ).getBody();

        if (response != null && Boolean.TRUE.equals(response.get("data"))) {
            return "Employee with name " + name + " deleted successfully.";
        } else {
            throw new RuntimeException("Failed to delete employee with name " + name);
        }
    }
}