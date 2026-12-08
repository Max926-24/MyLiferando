package de.ait.myliferando.dto.user;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Логин нового заведения",example = "pizza_roma")
    private String username;

    @NotBlank
    @Size(min = 10, max = 30)
    @Schema(description = "Пароль,от 10 до 30 символов",example = "secret12345")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}


