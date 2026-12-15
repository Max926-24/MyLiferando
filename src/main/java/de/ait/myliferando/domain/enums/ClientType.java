package de.ait.myliferando.domain.enums;

import java.util.Arrays;
import java.util.List;

public enum ClientType {

    RESTAURANT(true),
    SHOP(true),
    CAR_SERVICE(true),
    DRUG_STORE(true),
    // Алкоголь в России в общем случае нельзя продавать дистанционно (с доставкой),
    // поэтому покупателю в каталоге такие заведения не показываем.
    // Старый режим (заведение само заказывает курьера) для них работает как раньше.
    LIQUOR_STORE(false),
    OTHER(true);

    // Показывать ли заведения этого типа покупателю в каталоге
    private final boolean shownInCatalog;

    ClientType(boolean shownInCatalog) {
        this.shownInCatalog = shownInCatalog;
    }

    public boolean isShownInCatalog() {
        return shownInCatalog;
    }

    // Типы, скрытые из каталога: подставляются в запросы ClientRepository
    public static List<ClientType> hiddenFromCatalog() {
        return Arrays.stream(values())
                .filter(type -> !type.shownInCatalog)
                .toList();
    }
}
