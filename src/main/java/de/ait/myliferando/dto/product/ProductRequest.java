package de.ait.myliferando.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Тело запроса на создание и изменение товара. Поля одни и те же, поэтому класс один.
 * Заведение в запросе не указывается: сервер берёт его по токену (своё меню).
 */
public class ProductRequest {

    @Size(max = 100)
    @Schema(description = "Раздел меню, необязательно", example = "Пицца")
    private String category;

    @NotBlank
    @Size(max = 255)
    @Schema(description = "Название", example = "Маргарита 30 см")
    private String name;

    @Size(max = 1000)
    @Schema(description = "Состав, вес, объём; необязательно", example = "Томатный соус, моцарелла, базилик. 450 г")
    private String description;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    @Schema(description = "Цена в рублях, не больше двух знаков после запятой", example = "549.00")
    private BigDecimal price;

    @Schema(description = "Есть в наличии. При создании пусто = true, при изменении пусто = не менять",
            example = "true")
    private Boolean available;

    public ProductRequest() {
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
}
