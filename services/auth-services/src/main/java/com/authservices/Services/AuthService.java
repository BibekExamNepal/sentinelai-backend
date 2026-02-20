package com.authservices.Services;

import com.authservices.Dto.Request.LoginRequest;
import com.authservices.Dto.Response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
