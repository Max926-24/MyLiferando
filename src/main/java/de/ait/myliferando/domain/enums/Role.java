package de.ait.myliferando.domain.enums;

public enum Role {
    CLIENT,     // заведение-партнёр: ресторан, магазин, аптека
    COURIER,
    DISPATCHER,
    CUSTOMER    // покупатель: регистрируется сам (POST /auth/register), заказывает из каталога
}
