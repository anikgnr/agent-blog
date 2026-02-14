package com.blogsite.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login/admin")
    public String adminLogin() {
        return "login-admin";
    }
}
