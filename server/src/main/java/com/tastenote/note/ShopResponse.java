package com.tastenote.note;

import java.math.BigDecimal;

public record ShopResponse(Long id, String name, String city, String district, String address, Integer averagePrice, BigDecimal rating) {
    public static ShopResponse from(ShopEntity shop) {
        if (shop == null) {
            return null;
        }
        return new ShopResponse(shop.getId(), shop.getName(), shop.getCity(), shop.getDistrict(),
                shop.getAddress(), shop.getAveragePrice(), shop.getRating());
    }
}
