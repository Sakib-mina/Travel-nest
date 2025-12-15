package com.sajjathossansumon.travelnest.data.model

import java.io.Serializable

data class Item(
    var id: String = "",
    var userId: String = "",
    var type: String = "",
    var name: String = "",
    var location: String? = null,
    var description: String? = null,

    var touristCount: Int? = null,
    var seasonalVisitors: Int? = null,
    var ratingPlace: Double? = null,

    var price: Int? = null,
    var spicyLevel: String? = null,
    var ratingFood: Double? = null,

    var region: String? = null,
    var date: String? = null,
    var festivalType: String? = null,
    var visitorsEstimate: Int? = null,

    var imageUrl: String? = null
) : Serializable

