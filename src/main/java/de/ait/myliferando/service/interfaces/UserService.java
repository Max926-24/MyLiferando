package de.ait.myliferando.service.interfaces;

import de.ait.myliferando.dto.user.*;

public interface UserService {

    UserResponse register(UserCreateRequest request);

    UserResponse getByUsername(String username);

    // Самостоятельная регистрация: всегда роль CUSTOMER (покупатель)
    UserResponse registerCustomer(RegisterRequest registerRequest);

    LoginResponse login(LoginRequest request);
}
