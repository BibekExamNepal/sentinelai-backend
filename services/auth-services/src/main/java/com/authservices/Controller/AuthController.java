package com.authservices.Controller;

import com.authservices.Dto.Request.LoginRequest;
import com.authservices.Dto.Response.LoginResponse;
import com.authservices.Services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = {"/auth", "/"})
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping
    public String Test() {
        return "Bibek";
    }

   @PostMapping("/login")
    public ResponseEntity<String> login(LoginRequest request) {
       LoginResponse response = authService.login(request);

       return ResponseEntity.ok("Login successful");
    }
}

