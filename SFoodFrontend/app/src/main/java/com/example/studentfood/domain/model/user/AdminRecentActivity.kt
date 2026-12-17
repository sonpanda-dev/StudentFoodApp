package com.example.studentfood.domain.model.user

class AdminRecentActivity {
    var id: String? = null
    @JvmField
    var title: String? = null
    @JvmField
    var description: String? = null
    @JvmField
    var timestamp: Long = 0
    @JvmField
    var type: String? = null // CLAIM, REVIEW, POST, USER

    constructor()

    constructor(id: String?, title: String?, description: String?, timestamp: Long, type: String?) {
        this.id = id
        this.title = title
        this.description = description
        this.timestamp = timestamp
        this.type = type
    }
}
