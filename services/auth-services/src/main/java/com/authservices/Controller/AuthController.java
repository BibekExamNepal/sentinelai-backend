package com.authservices.Controller;

import com.authservices.Dto.Request.LoginRequest;
import com.authservices.Dto.Response.ApiResponse;
import com.authservices.Dto.Response.LoginResponse;
import com.authservices.Dto.Response.UserResponse;
import com.authservices.Services.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = {"/auth", "/"})
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        logger.info("login : {}", request);


        LoginResponse login = authService.login(request);
        authService.setJwtCookie(response, login.getAccessToken());
        logger.info("login response : {}", response);

        return ResponseEntity.ok(ApiResponse.success(login));
    }


    @GetMapping("/loggedInUser")
    public ResponseEntity<UserResponse> getCurrentUser() {
        logger.info("getCurrentUser");
        UserResponse user = authService.getLoginUser();
        logger.info("Current user : {}", user);
        return ResponseEntity.ok(user);
    }


}

