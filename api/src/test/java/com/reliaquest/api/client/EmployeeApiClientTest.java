package com.reliaquest.api.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.model.MockEmployeeDTO;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

class EmployeeApiClientTest {

    @Mock
    private RestTemplate restTemplate;

    private ObjectMapper objectMapper;
    private EmployeeApiClient employeeApiClient;
    private final String baseUrl = "http://localhost:8112/api/v1/employee";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        objectMapper = new ObjectMapper();
        employeeApiClient = new EmployeeApiClient(restTemplate, baseUrl, objectMapper);
    }

    @Test
    void testGetAllEmployees() {
        Map<String, Object> employeeMap = Map.of(
                "id", "1",
                "employee_name", "John Doe",
                "employee_salary", 50000,
                "employee_age", 30,
                "employee_title", "Developer",
                "employee_email", "john@example.com"
        );
        Map<String, Object> mockResponse = Map.of("data", List.of(employeeMap));

        when(restTemplate.getForObject(baseUrl, Map.class)).thenReturn(mockResponse);

        List<MockEmployeeDTO> result = employeeApiClient.getAllEmployees();

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getEmployeeName());
        assertEquals(50000, result.get(0).getEmployeeSalary());
        verify(restTemplate, times(1)).getForObject(baseUrl, Map.class);
    }

    @Test
    void testGetEmployeeById() {
        String id = "123";
        Map<String, Object> employeeMap = Map.of(
                "id", id,
                "employee_name", "Jane Smith",
                "employee_salary", 60000,
                "employee_age", 28,
                "employee_title", "Manager",
                "employee_email", "jane@example.com"
        );
        Map<String, Object> mockResponse = Map.of("data", employeeMap);

        when(restTemplate.getForObject(baseUrl + "/" + id, Map.class)).thenReturn(mockResponse);

        MockEmployeeDTO result = employeeApiClient.getEmployeeById(id);

        assertNotNull(result);
        assertEquals("Jane Smith", result.getEmployeeName());
        assertEquals(60000, result.getEmployeeSalary());
        verify(restTemplate, times(1)).getForObject(baseUrl + "/" + id, Map.class);
    }

    @Test
    void testCreateEmployee() {
        EmployeeInput input = new EmployeeInput();
        input.setName("Alice");
        input.setSalary(45000);
        input.setAge(25);
        input.setTitle("Developer");

        Map<String, Object> employeeMap = Map.of(
                "id", "456",
                "employee_name", "Alice",
                "employee_salary", 45000,
                "employee_age", 25,
                "employee_title", "Developer",
                "employee_email", "alice@example.com"
        );
        Map<String, Object> mockResponse = Map.of("data", employeeMap);

        when(restTemplate.postForObject(baseUrl, input, Map.class)).thenReturn(mockResponse);

        MockEmployeeDTO result = employeeApiClient.createEmployee(input);

        assertNotNull(result);
        assertEquals("Alice", result.getEmployeeName());
        assertEquals(45000, result.getEmployeeSalary());
        verify(restTemplate, times(1)).postForObject(baseUrl, input, Map.class);
    }

    @Test
    void testDeleteEmployeeById() {
        String name = "Ms. Adan Reynolds";
        Map<String, Object> mockResponse = Map.of("data", true);

        when(restTemplate.exchange(eq(baseUrl), eq(HttpMethod.DELETE), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(mockResponse));

        boolean result = employeeApiClient.deleteEmployeeById(name);

        assertTrue(result);
        verify(restTemplate, times(1))
                .exchange(eq(baseUrl), eq(HttpMethod.DELETE), any(HttpEntity.class), eq(Map.class));
    }

    @Test
    void testDeleteEmployeeById_nullData() {
        String id = "123";
        when(restTemplate.exchange(eq(baseUrl), eq(HttpMethod.DELETE),
                any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of()));

        assertFalse(employeeApiClient.deleteEmployeeById(id));
    }

    @Test
    void testDeleteEmployeeById_unexpectedDataType() {
        String id = "123";
        when(restTemplate.exchange(eq(baseUrl), eq(HttpMethod.DELETE),
                any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("data", "not-boolean")));

        assertFalse(employeeApiClient.deleteEmployeeById(id));
    }
}