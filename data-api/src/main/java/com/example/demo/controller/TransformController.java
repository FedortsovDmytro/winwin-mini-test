package com.example.demo.controller;


import com.example.demo.dto.TransformRequest;
import com.example.demo.dto.TransformResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TransformController {

    @Value("${internal.token}")
    private String internalToken;

    @PostMapping("/transform")
    public ResponseEntity<Object>transform(
            @RequestHeader(value = "X-Internal-Token", required = false) String token,
            @RequestBody TransformRequest request
    ) {
        System.out.println("Received token: " + token);
        System.out.println("Expected token: " + internalToken);


        if (token == null || !token.equals(internalToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Forbidden");
        }

        String result = new StringBuilder(request.text())
                .reverse()
                .toString()
                .toUpperCase();

        return ResponseEntity.ok(new TransformResponse(result));
    }
}