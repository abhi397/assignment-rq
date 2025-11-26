package com.reliaquest.api.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.model.MockEmployeeDTO;
import com.reliaquest.api.service.IEmployeeService;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IEmployeeService employeeService;

    @Test
    void testGetAllEmployees_multiEmployees() throws Exception {
        MockEmployeeDTO e1 = new MockEmployeeDTO();
        MockEmployeeDTO e2 = new MockEmployeeDTO();

        when(employeeService.getAllEmployees()).thenReturn(List.of(e1, e2));

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testGetAllEmployees_emptyList() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // -----------------------------------------------------------------------
    // GET: EMPLOYEE BY ID
    // -----------------------------------------------------------------------
    @Test
    void testGetEmployeeById_success() throws Exception {
        MockEmployeeDTO dto = new MockEmployeeDTO();
        when(employeeService.getEmployeeById("10")).thenReturn(dto);

        mockMvc.perform(get("/api/v1/employee/10"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetEmployeeById_nullResponse() throws Exception {
        when(employeeService.getEmployeeById("10")).thenReturn(null);

        mockMvc.perform(get("/api/v1/employee/10"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    // -----------------------------------------------------------------------
    // GET: SEARCH BY NAME
    // -----------------------------------------------------------------------
    @Test
    void testSearchEmployeeByName() throws Exception {
        when(employeeService.getEmployeesByNameSearch("jo"))
                .thenReturn(List.of(new MockEmployeeDTO()));

        mockMvc.perform(get("/api/v1/employee/search/jo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    // empty search results
    @Test
    void testSearchEmployeeByName_noMatches() throws Exception {
        when(employeeService.getEmployeesByNameSearch("zzz"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/employee/search/zzz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // -----------------------------------------------------------------------
    // GET: HIGHEST SALARY
    // -----------------------------------------------------------------------
    @Test
    void testGetHighestSalary() throws Exception {
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(90000);

        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().string("90000"));
    }

    // -----------------------------------------------------------------------
    // GET: TOP 10 HIGHEST EARNING NAMES
    // -----------------------------------------------------------------------
    @Test
    void testGetTop10HighestEarningEmployeeNames() throws Exception {
        when(employeeService.getTopTenHighestEarningEmployeeNames())
                .thenReturn(List.of("John", "Mary"));

        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // -----------------------------------------------------------------------
    // POST: CREATE EMPLOYEE
    // -----------------------------------------------------------------------
    @Test
    void testCreateEmployee_success() throws Exception {
        MockEmployeeDTO responseDto = new MockEmployeeDTO();
        when(employeeService.createEmployee(any(EmployeeInput.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                         {
                           "name": "John",
                           "salary": 5000,
                           "age": 28,
                           "title": "Engineer"
                         }
                         """))
                .andExpect(status().isOk());
    }

    @Test
    void testCreateEmployee_nullResponse() throws Exception {
        when(employeeService.createEmployee(any(EmployeeInput.class))).thenReturn(null);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                         {
                           "name": "John",
                           "salary": 5000,
                           "age": 28,
                           "title": "Engineer"
                         }
                         """))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void testCreateEmployee_validationError() throws Exception {
        // Causes BAD_REQUEST because controller catches exceptions
        when(employeeService.createEmployee(any(EmployeeInput.class)))
                .thenThrow(new RuntimeException("Bad input"));

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // -----------------------------------------------------------------------
    // DELETE: STRICT VERIFICATION, SUCCESS + ERROR
    // -----------------------------------------------------------------------
    @Test
    void testDeleteEmployee_success() throws Exception {
        when(employeeService.deleteEmployeeById("123"))
                .thenReturn("Deleted");

        mockMvc.perform(delete("/api/v1/employee/123"))
                .andExpect(status().isOk())
                .andExpect(content().string("Deleted"));

        verify(employeeService, times(1)).deleteEmployeeById("123");
        verifyNoMoreInteractions(employeeService);
    }

    @Test
    void testDeleteEmployee_notFound() throws Exception {
        when(employeeService.deleteEmployeeById("999"))
                .thenThrow(new RuntimeException("Not found"));

        mockMvc.perform(delete("/api/v1/employee/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Not found"));
    }
}
