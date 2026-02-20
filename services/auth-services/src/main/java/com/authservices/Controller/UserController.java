package com.authservices.Controller;


import com.authservices.Dto.Request.RegisterRequest;
import com.authservices.Dto.Response.UserResponse;
import com.authservices.Services.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final Logger logger = LoggerFactory.getLogger(UserController.class);

    @PostMapping
    public ResponseEntity<RegisterRequest> registerUser(@RequestBody RegisterRequest request) {
        logger.info("registerUser : {}", request);
        userService.register(request);
        return ResponseEntity.ok(request);
    }

    @GetMapping("/identifier")
    public ResponseEntity<UserResponse> getUserByIdentifier(
            @RequestParam("identifier") String identifier
    ) {
        UserResponse user = userService.getUserByIdentifier(identifier);
        return ResponseEntity.ok(user);
    }
}
