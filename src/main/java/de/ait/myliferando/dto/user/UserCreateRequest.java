package de.ait.myliferando.dto.user;

import de.ait.myliferando.domain.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UserCreateRequest {

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Логин нового пользователя", example = "courier3")
    private String username;

    @NotBlank
    @Size(min = 10, max = 30)
    @Schema(description = "Пароль, от 10 до 30 символов", example = "secret12345")
    private String password;

    @NotNull
    @Schema(description = "Роль пользователя", example = "COURIER")
    private Role role;

    public UserCreateRequest() {
    }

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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
