package de.ait.myliferando.service.interfaces;

import de.ait.myliferando.dto.product.ProductRequest;
import de.ait.myliferando.dto.product.ProductResponse;

import java.util.List;

/**
 * Меню заведения. Во всех методах username — тот, кто вошёл (из токена):
 * по нему находим его заведение, и работать можно только со своими товарами.
 */
public interface ProductService {

    List<ProductResponse> findMy(String username);

    ProductResponse create(ProductRequest request, String username);

    ProductResponse update(Long id, ProductRequest request, String username);

    void delete(Long id, String username);
}
