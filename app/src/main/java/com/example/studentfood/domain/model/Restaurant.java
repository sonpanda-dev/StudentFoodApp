package com.example.studentfood.domain.model;

import java.io.Serializable;

public class Restaurant extends Place implements Serializable {
    private String restaurantId;
    private String ownerId;

    public Restaurant() {
        super();
    }

    public String getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(String restaurantId) {
        this.restaurantId = restaurantId;
        if (getId() == null) setId(restaurantId);
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }
}
