package com.example.studentfood.domain.model.common

import java.io.Serializable

/**
 * Model Tag: Dùng để phân loại các đặc điểm của đánh giá (Ngon, Rẻ, Không gian sạch...).
 */
class Tag : Serializable {
    @JvmField
    var name: String? = null
    @JvmField
    var type: String? = null

    constructor()

    constructor(name: String?, type: String?) {
        this.name = name
        this.type = type
    }
}
