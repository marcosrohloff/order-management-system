package br.com.microservices.userservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserServiceController {

    @GetMapping("/api/user/health")
    public String healthCheck() {
        return "User Service is up and running!";
    }
}
