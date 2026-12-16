package de.ait.myliferando.service.interfaces;

import de.ait.myliferando.domain.enums.ClientType;
import de.ait.myliferando.dto.catalog.CatalogPartnerResponse;
import de.ait.myliferando.dto.product.ProductResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * Публичный каталог для покупателей: работает без входа.
 */
public interface CatalogService {

    // type = null — все типы заведений
    List<CatalogPartnerResponse> findPartners(ClientType type);

    CatalogPartnerResponse getPartner(Long id);

    // Меню заведения: только товары в наличии
    List<ProductResponse> findMenu(Long partnerId);

    // Стоимость доставки: покупатель видит её до оформления заказа
    BigDecimal getDeliveryFee();
}
