package com.authservices.Services;

import com.authservices.Dto.Request.RegisterRequest;
import com.authservices.Dto.Response.UserResponse;

public interface UserService {
   void register(RegisterRequest request);

   UserResponse getUserByIdentifier(String identifier);
}
