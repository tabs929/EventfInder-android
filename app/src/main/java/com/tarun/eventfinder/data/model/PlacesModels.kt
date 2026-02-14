package com.tarun.eventfinder.data.model

import com.google.gson.annotations.SerializedName

data class PlacesAutocompleteResponse(
    @SerializedName("predictions")
    val predictions: List<PlacePrediction>?,
    @SerializedName("status")
    val status: String?
)

data class PlacePrediction(
    @SerializedName("description")
    val description: String?,
    @SerializedName("place_id")
    val placeId: String?,
    @SerializedName("structured_formatting")
    val structuredFormatting: StructuredFormatting?
)

data class StructuredFormatting(
    @SerializedName("main_text")
    val mainText: String?,
    @SerializedName("secondary_text")
    val secondaryText: String?
)

