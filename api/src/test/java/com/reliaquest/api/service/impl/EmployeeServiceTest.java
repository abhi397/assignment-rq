package com.reliaquest.api.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.model.MockEmployeeDTO;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeApiClient employeeApiClient;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void testGetAllEmployees() {
        when(employeeApiClient.getAllEmployees()).thenReturn(List.of(new MockEmployeeDTO()));

        List<MockEmployeeDTO> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
        verify(employeeApiClient, times(1)).getAllEmployees();
    }
}
