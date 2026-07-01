package com.example.studentfood.domain.model;

import java.io.Serializable;

/**
 * Model Tag: Dùng để phân loại các đặc điểm của đánh giá (Ngon, Rẻ, Không gian sạch...).
 */
public class Tag implements Serializable {
    private String name;
    private String type;

    public Tag() {
    }

    public Tag(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
