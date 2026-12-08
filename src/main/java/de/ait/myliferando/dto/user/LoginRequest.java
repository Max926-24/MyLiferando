package de.ait.myliferando.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank
    @Schema(description = "Логин пользователя",example = "client1")
    private String username;

    @NotBlank
    @Schema(description = "Пароль",example = "secret12345")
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
