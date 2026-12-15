package de.ait.myliferando.dto.mapping;

import de.ait.myliferando.domain.Product;
import de.ait.myliferando.dto.product.ProductRequest;
import de.ait.myliferando.dto.product.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "client.id", target = "clientId")
    ProductResponse mapEntityToDto(Product entity);

    // client ставит сервис (по токену), available тоже сервис: у него правило «пусто = true»
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "available", ignore = true)
    Product mapDtoToEntity(ProductRequest dto);
}
