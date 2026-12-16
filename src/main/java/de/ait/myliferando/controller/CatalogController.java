package de.ait.myliferando.controller;

import de.ait.myliferando.domain.enums.ClientType;
import de.ait.myliferando.dto.catalog.CatalogPartnerResponse;
import de.ait.myliferando.dto.catalog.DeliveryInfoResponse;
import de.ait.myliferando.dto.product.ProductResponse;
import de.ait.myliferando.service.interfaces.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Каталог для покупателей. Открыт без входа (см. SecurityConfig),
 * как в приложениях доставки: смотреть меню можно до регистрации.
 */
@RestController
@RequestMapping("/catalog")
@Tag(name = "Каталог", description = "Заведения и их меню для покупателей, без входа")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/partners")
    @Operation(summary = "Список заведений, где есть что купить")
    public List<CatalogPartnerResponse> findPartners(
            @Parameter(description = "Тип заведения; без него — все", example = "RESTAURANT")
            @RequestParam(required = false) ClientType type) {
        return service.findPartners(type);
    }

    @GetMapping("/partners/{id}")
    @Operation(summary = "Одно заведение")
    public CatalogPartnerResponse getPartner(@PathVariable Long id) {
        return service.getPartner(id);
    }

    @GetMapping("/delivery")
    @Operation(summary = "Стоимость доставки в рублях")
    public DeliveryInfoResponse delivery() {
        return new DeliveryInfoResponse(service.getDeliveryFee());
    }

    @GetMapping("/partners/{id}/products")
    @Operation(summary = "Меню заведения: только то, что есть в наличии, по разделам")
    public List<ProductResponse> findMenu(@PathVariable Long id) {
        return service.findMenu(id);
    }
}
