package com.authservices.Services;

import com.authservices.Dto.Request.LoginRequest;
import com.authservices.Dto.Response.LoginResponse;
import com.authservices.Dto.Response.UserResponse;
import com.authservices.Entity.User;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
    void setJwtCookie(HttpServletResponse response, String token);
    UserResponse getLoginUser();
}
