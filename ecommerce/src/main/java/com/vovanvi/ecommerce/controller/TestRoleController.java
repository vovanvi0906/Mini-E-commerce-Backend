package com.vovanvi.ecommerce.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping
public class TestRoleController {

    @GetMapping("/api/user/profile")
    public Map<String, String> userProfile() {
        return Map.of("message", "User profile endpoint accessed successfully");
    }

    @GetMapping("/api/admin/dashboard")
    public Map<String, String> adminDashboard() {
        return Map.of("message", "Admin dashboard endpoint accessed successfully");
    }
}
