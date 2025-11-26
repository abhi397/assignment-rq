package com.reliaquest.api;

import com.reliaquest.api.client.EmployeeApiClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class ApiApplicationTest {

    @MockBean
    private EmployeeApiClient employeeApiClient;

    @Test
    void someTest() {
        // do the thing here
    }
}
