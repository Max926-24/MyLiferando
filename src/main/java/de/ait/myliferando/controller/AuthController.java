package de.ait.myliferando.controller;

import de.ait.myliferando.dto.user.LoginRequest;
import de.ait.myliferando.dto.user.LoginResponse;
import de.ait.myliferando.dto.user.RegisterRequest;

import de.ait.myliferando.dto.user.UserResponse;
import de.ait.myliferando.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Вход и регистрация", description = "Получение токена и регистрация покупателя")
public class AuthController {

    private final UserService service;


    public AuthController(UserService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Зарегистрироваться покупателем (роль CUSTOMER)")
    public UserResponse register(@Valid @RequestBody RegisterRequest registerRequest) {
        return service.registerCustomer(registerRequest);
    }

    @PostMapping("/login")
    @Operation(summary = "Войти и получить токен")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

}
