package de.ait.myliferando.dto.client;

import de.ait.myliferando.domain.enums.ClientType;
import de.ait.myliferando.domain.enums.LegalType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.ElementKind;
import jakarta.validation.constraints.*;

public class ClientCreateRequest {

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Имя клиента", example = "pizza_roma")
    private String name;

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Адрес ", example = "ул.Ленина 16")
    private String address;

    @NotBlank
    @Email
    @Size(max = 255)
    @Schema(description = "Эл.почта ", example = "max.mustermann@gmail.com")
    private String email;

    @NotBlank
    @Size(max = 20)
    @Schema(description = "Телефон,до 20 символов", example = "+78902564536")
    private String phone;

    @NotNull
    @Schema(description = "Тип заведения", example = "RESTAURANT")
    private ClientType clientType;

    @NotNull
    @Schema(description = "Правовая форма", example = "LEGAL_ENTITY")
    private LegalType legalType;

    @Pattern(regexp = "\\d{10}|\\d{12}")
    @Schema(description = "ИНН: 10 или 12 цифр, можно не указывать", example = "7707083893")
    private String inn;

    @NotBlank
    @Schema(description = "Логин существующего пользователя с ролью клиента", example = "client2")
    private String username;


    public ClientCreateRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public ClientType getClientType() {
        return clientType;
    }

    public void setClientType(ClientType clientType) {
        this.clientType = clientType;
    }

    public LegalType getLegalType() {
        return legalType;
    }

    public void setLegalType(LegalType legalType) {
        this.legalType = legalType;
    }

    public String getInn() {
        return inn;
    }

    public void setInn(String inn) {
        this.inn = inn;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}



