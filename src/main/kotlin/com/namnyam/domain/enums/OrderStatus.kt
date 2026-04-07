package com.namnyam.domain.enums

enum class OrderStatus {
    CREATED,
    CONFIRMED,
    COOKING,
    READY_FOR_DELIVERY,
    ASSIGNED_TO_COURIER,
    PICKED_UP,
    ON_THE_WAY,
    DELIVERED,
    CANCELED,
    FAILED_DELIVERY
}