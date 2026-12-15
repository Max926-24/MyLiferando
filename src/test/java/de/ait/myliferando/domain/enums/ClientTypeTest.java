package de.ait.myliferando.domain.enums;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ClientTypeTest {

    @Test
    void hiddenFromCatalog_containsOnlyLiquorStore() {
        assertThat(ClientType.hiddenFromCatalog()).containsExactly(ClientType.LIQUOR_STORE);
    }

    @Test
    void restaurantShopAndDrugStore_areShownInCatalog() {
        assertThat(ClientType.RESTAURANT.isShownInCatalog()).isTrue();
        assertThat(ClientType.SHOP.isShownInCatalog()).isTrue();
        assertThat(ClientType.DRUG_STORE.isShownInCatalog()).isTrue();
    }
}
