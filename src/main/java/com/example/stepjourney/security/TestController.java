package com.example.stepjourney.security;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.stepjourney.security.SecurityConfig.API_VERSION;

@RestController
@RequestMapping(API_VERSION + "/test")
public class TestController {

    @GetMapping("/anon")
    String testAnon() {
        return "Hello";
    }

    @GetMapping("/user")
    String tesUser() {
        return "Hello User";
    }
}
