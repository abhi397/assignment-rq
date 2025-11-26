package com.reliaquest.api.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.model.EmployeeInput;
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

    // ------------------------------------------------------------------------
    // getAllEmployees
    // ------------------------------------------------------------------------
    @Test
    void testGetAllEmployees() {
        when(employeeApiClient.getAllEmployees())
                .thenReturn(List.of(new MockEmployeeDTO()));

        List<MockEmployeeDTO> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
        verify(employeeApiClient).getAllEmployees();
        verifyNoMoreInteractions(employeeApiClient);
    }

    // ------------------------------------------------------------------------
    // getEmployeesByNameSearch
    // ------------------------------------------------------------------------
    @Test
    void testGetEmployeesByNameSearch_matches() {
        MockEmployeeDTO e1 = new MockEmployeeDTO();
        e1.setEmployeeName("John Doe");

        MockEmployeeDTO e2 = new MockEmployeeDTO();
        e2.setEmployeeName("Alice");

        when(employeeApiClient.getAllEmployees()).thenReturn(List.of(e1, e2));

        List<MockEmployeeDTO> result = employeeService.getEmployeesByNameSearch("jo");

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getEmployeeName());
    }

    @Test
    void testGetEmployeesByNameSearch_caseInsensitive() {
        MockEmployeeDTO e1 = new MockEmployeeDTO();
        e1.setEmployeeName("Michael");

        when(employeeApiClient.getAllEmployees()).thenReturn(List.of(e1));

        List<MockEmployeeDTO> result = employeeService.getEmployeesByNameSearch("MiCH");

        assertEquals(1, result.size());
    }

    @Test
    void testGetEmployeesByNameSearch_noResults() {
        when(employeeApiClient.getAllEmployees())
                .thenReturn(List.of());

        List<MockEmployeeDTO> result = employeeService.getEmployeesByNameSearch("xyz");

        assertTrue(result.isEmpty());
    }

    // ------------------------------------------------------------------------
    // getEmployeeById
    // ------------------------------------------------------------------------
    @Test
    void testGetEmployeeById_success() {
        MockEmployeeDTO dto = new MockEmployeeDTO();
        when(employeeApiClient.getEmployeeById("1")).thenReturn(dto);

        MockEmployeeDTO result = employeeService.getEmployeeById("1");

        assertEquals(dto, result);
    }

    @Test
    void testGetEmployeeById_nullResponse() {
        when(employeeApiClient.getEmployeeById("1")).thenReturn(null);

        MockEmployeeDTO result = employeeService.getEmployeeById("1");

        assertNull(result);
    }

    // ------------------------------------------------------------------------
    // getHighestSalaryOfEmployees
    // ------------------------------------------------------------------------
    @Test
    void testGetHighestSalaryOfEmployees() {
        MockEmployeeDTO e1 = new MockEmployeeDTO();
        e1.setEmployeeSalary(5000);

        MockEmployeeDTO e2 = new MockEmployeeDTO();
        e2.setEmployeeSalary(7000);

        when(employeeApiClient.getAllEmployees()).thenReturn(List.of(e1, e2));

        int result = employeeService.getHighestSalaryOfEmployees();
        assertEquals(7000, result);
    }

    @Test
    void testGetHighestSalaryOfEmployees_emptyList() {
        when(employeeApiClient.getAllEmployees()).thenReturn(List.of());

        int result = employeeService.getHighestSalaryOfEmployees();
        assertEquals(0, result);
    }

    // ------------------------------------------------------------------------
    // getTopTenHighestEarningEmployeeNames
    // ------------------------------------------------------------------------
    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        MockEmployeeDTO e1 = new MockEmployeeDTO();
        e1.setEmployeeName("A");
        e1.setEmployeeSalary(9000);

        MockEmployeeDTO e2 = new MockEmployeeDTO();
        e2.setEmployeeName("B");
        e2.setEmployeeSalary(8000);

        MockEmployeeDTO e3 = new MockEmployeeDTO();
        e3.setEmployeeName("C");
        e3.setEmployeeSalary(7000);

        when(employeeApiClient.getAllEmployees()).thenReturn(List.of(e1, e2, e3));

        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        assertEquals(List.of("A", "B", "C"), result);
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames_limitedTo10() {
        List<MockEmployeeDTO> employees =
                java.util.stream.IntStream.range(1, 20)
                        .mapToObj(i -> {
                            MockEmployeeDTO e = new MockEmployeeDTO();
                            e.setEmployeeName("Emp" + i);
                            e.setEmployeeSalary(1000 + i);
                            return e;
                        }).toList();

        when(employeeApiClient.getAllEmployees()).thenReturn(employees);

        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        assertEquals(10, result.size());
    }

    // ------------------------------------------------------------------------
    // createEmployee
    // ------------------------------------------------------------------------
    @Test
    void testCreateEmployee() {
        EmployeeInput input = new EmployeeInput();
        MockEmployeeDTO output = new MockEmployeeDTO();

        when(employeeApiClient.createEmployee(input)).thenReturn(output);

        MockEmployeeDTO result = employeeService.createEmployee(input);

        assertEquals(output, result);
        verify(employeeApiClient).createEmployee(input);
    }

    // ------------------------------------------------------------------------
    // deleteEmployeeById
    // ------------------------------------------------------------------------
    @Test
    void testDeleteEmployeeById_success() {
        when(employeeApiClient.deleteEmployeeById("123")).thenReturn(true);

        String msg = employeeService.deleteEmployeeById("123");

        assertEquals("Employee with id 123 deleted successfully.", msg);
    }

    @Test
    void testDeleteEmployeeById_notFound() {
        when(employeeApiClient.deleteEmployeeById("999")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> employeeService.deleteEmployeeById("999"));

        assertEquals("Employee with name '999' not found", ex.getMessage());
    }
}
