package de.ait.myliferando.dto.courier;

import de.ait.myliferando.domain.enums.Transport;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CourierUpdateRequest {

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Имя курьера",example = "Иван Петров")
    private String name;

    @NotBlank
    @Size(max = 20)
    @Schema(description = "Телефон, до 20 символов",example = "+79623457684")
    private String phone;

    @NotNull
    @Schema(description = "Транспорт",example = "BIKE")
    private Transport transport;

    public CourierUpdateRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Transport getTransport() {
        return transport;
    }

    public void setTransport(Transport transport) {
        this.transport = transport;
    }
}
