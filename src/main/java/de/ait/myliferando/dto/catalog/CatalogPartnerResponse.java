package de.ait.myliferando.dto.catalog;

import de.ait.myliferando.domain.enums.ClientType;

/**
 * Заведение глазами покупателя. Только то, что видно в приложении доставки:
 * email, телефон, ИНН и юридическая форма сюда намеренно не попадают.
 */
public class CatalogPartnerResponse {

    private Long id;
    private String name;
    private ClientType clientType;
    private String address;

    public CatalogPartnerResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ClientType getClientType() {
        return clientType;
    }

    public void setClientType(ClientType clientType) {
        this.clientType = clientType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
