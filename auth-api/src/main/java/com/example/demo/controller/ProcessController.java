package com.example.demo.controller;

import com.example.demo.DAO.ProcessRequest;
import com.example.demo.DAO.ProcessResponse;
import com.example.demo.entity.ProcessingLog;
import com.example.demo.entity.User;
import com.example.demo.service.ProcessingLogRepository;
import com.example.demo.service.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api")
public class ProcessController {

    private final RestTemplate restTemplate;
    private final UserRepository userRepository;
    private final ProcessingLogRepository processingLogRepository;

    @Value("${internal.token}")
    private String internalToken;

    public ProcessController(
            RestTemplate restTemplate,
            UserRepository userRepository,
            ProcessingLogRepository processingLogRepository
    ) {
        this.restTemplate = restTemplate;
        this.userRepository = userRepository;
        this.processingLogRepository = processingLogRepository;
    }

    @PostMapping("/process")
    public ProcessResponse process(
            Authentication authentication,
            @RequestBody ProcessRequest request
    ) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Internal-Token", internalToken);

        HttpEntity<ProcessRequest> entity =
                new HttpEntity<>(request, headers);

        ProcessResponse response = restTemplate.postForObject(
                "http://data-api:8081/api/transform",
                entity,
                ProcessResponse.class
        );

        if (response == null) {
            throw new RuntimeException("No response from data-api");
        }

        ProcessingLog log = new ProcessingLog();
        log.setUserId(user.getId());
        log.setInputText(request.text());
        log.setOutputText(response.result());

        processingLogRepository.save(log);

        return response;
    }
}