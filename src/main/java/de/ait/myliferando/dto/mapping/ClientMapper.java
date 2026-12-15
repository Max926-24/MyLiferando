package de.ait.myliferando.dto.mapping;

import de.ait.myliferando.domain.Client;
import de.ait.myliferando.dto.catalog.CatalogPartnerResponse;
import de.ait.myliferando.dto.client.ClientCreateRequest;
import de.ait.myliferando.dto.client.ClientResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    ClientResponse mapEntityToDto(Client entity);

    CatalogPartnerResponse mapEntityToCatalogDto(Client entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user",ignore = true)
    Client mapDtoToEntity(ClientCreateRequest dto);


}
