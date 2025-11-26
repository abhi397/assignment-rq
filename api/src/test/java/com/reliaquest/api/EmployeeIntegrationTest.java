package com.reliaquest.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.model.MockEmployeeDTO;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class EmployeeIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private EmployeeApiClient employeeApiClient; // <-- mock external dependency

    @Test
    public void testGetAllEmployees() {
        when(employeeApiClient.getAllEmployees()).thenReturn(List.of(new MockEmployeeDTO()));

        ResponseEntity<List> response = restTemplate.getForEntity("/api/v1/employee", List.class);

        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    public void testCreateEmployee() {
        when(employeeApiClient.createEmployee(new EmployeeInput())).thenReturn(new MockEmployeeDTO());

        ResponseEntity<MockEmployeeDTO> response =
                restTemplate.postForEntity("/api/v1/employee", new EmployeeInput(), MockEmployeeDTO.class);

        assertEquals(200, response.getStatusCodeValue());
    }
}
