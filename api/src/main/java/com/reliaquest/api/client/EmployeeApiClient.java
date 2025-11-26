package com.reliaquest.api.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.model.EmployeeInput;
import com.reliaquest.api.model.MockEmployeeDTO;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class EmployeeApiClient {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeApiClient.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;
    @Autowired
    private ObjectMapper objectMapper;

    public EmployeeApiClient(RestTemplate restTemplate,
                             @Value("${mock.api.base-url}") String baseUrl, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.objectMapper = objectMapper;
    }

    public List<MockEmployeeDTO> getAllEmployees() {
        logger.info("Fetching all employees from API");

        Map<String, Object> response = restTemplate.getForObject(baseUrl, Map.class);
        logger.debug("Response received: {}", response);

        List<Map<String, Object>> rawList = (List<Map<String, Object>>) response.get("data");

        return rawList.stream()
                .map(item -> objectMapper.convertValue(item, MockEmployeeDTO.class))
                .toList();
    }

    public MockEmployeeDTO getEmployeeById(String id) {
        logger.info("Fetching employee with ID: {}", id);
        String url = baseUrl + "/" + id;

        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        logger.debug("Response received for ID {}: {}", id, response);

        if (response == null || response.get("data") == null) {
            return null;
        }

        return objectMapper.convertValue(response.get("data"), MockEmployeeDTO.class);
    }

    public MockEmployeeDTO createEmployee(EmployeeInput employeeInput) {
        logger.info("Creating employee with input: {}", employeeInput);

        Map<String, Object> response = restTemplate.postForObject(baseUrl, employeeInput, Map.class);
        logger.debug("Response received after creation: {}", response);

        if (response == null || response.get("data") == null) {
            return null;
        }

        return objectMapper.convertValue(response.get("data"), MockEmployeeDTO.class);
    }

    public boolean deleteEmployeeById(String id) {
        logger.info("Deleting employee with id: {}", id);
        String url = baseUrl;
        Map<String, String> requestBody = Map.of("name", id);

        Map<String, Object> response = restTemplate
                .exchange(url, HttpMethod.DELETE, new HttpEntity<>(requestBody), Map.class)
                .getBody();

        logger.debug("Response received after deletion: {}", response);

        if (response == null || response.get("data") == null) {
            return false;
        }

        Object data = response.get("data");
        if (data instanceof Boolean) {
            return (Boolean) data;
        }

        logger.warn("Unexpected response type for deletion: {}", data);
        return false;
    }

}
