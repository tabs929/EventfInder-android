package com.tarun.eventfinder.data.model


import com.google.gson.annotations.SerializedName

// ---------- SEARCH RESPONSE ----------

data class SearchResponse(
    @SerializedName("_embedded")
    val embedded: EmbeddedEvents?
)

data class EmbeddedEvents(
    val events: List<TmEvent>?
)

data class TmEvent(
    val id: String?,
    val name: String?,
    val url: String?,
    val images: List<TmImage>?,
    val dates: TmDates?,
    val classifications: List<TmClassification>?,
    @SerializedName("_embedded")
    val embedded: TmEventEmbedded?,
    val priceRanges: List<TmPriceRange>? = null,
    val info: String? = null,
    val seatmap: TmSeatmap? = null
)

data class TmImage(
    val ratio: String?,
    val url: String?,
    val width: Int?,
    val height: Int?,
    val fallback: Boolean?
)

data class TmDates(
    val start: TmStart?,
    val status: TmStatus? = null
)

data class TmStart(
    val localDate: String?,
    val localTime: String?
)

data class TmClassification(
    val segment: TmSegment?,
    val genre: TmGenre? = null,
    val subGenre: TmSubGenre? = null,
    val type: TmType? = null,
    val subType: TmSubType? = null
)

data class TmSegment(
    val name: String?
)

data class TmGenre(
    val name: String?
)

data class TmSubGenre(
    val name: String?
)

data class TmType(
    val name: String?
)

data class TmSubType(
    val name: String?
)

data class TmStatus(
    val code: String?
)

data class TmPriceRange(
    val min: Double?,
    val max: Double?,
    val currency: String?
)

// Embedded venues + attractions
data class TmEventEmbedded(
    val venues: List<TmVenue>?,
    val attractions: List<TmAttraction>?
)

data class TmVenue(
    val name: String?,
    val url: String? = null,
    val images: List<TmImage>? = null,
    val address: TmAddress?,
    val city: TmCity?,
    val state: TmState?,
    @SerializedName("boxOfficeInfo")
    val boxOfficeInfo: TmBoxOfficeInfo?,
    @SerializedName("generalInfo")
    val generalInfo: TmGeneralInfo?,
    val location: TmLocation?
)

data class TmGeneralInfo(
    @SerializedName("generalRule")
    val generalRule: String?,
    @SerializedName("childRule")
    val childRule: String?
)

data class TmBoxOfficeInfo(
    @SerializedName("phoneNumberDetail")
    val phoneNumberDetail: String?,
    @SerializedName("openHoursDetail")
    val openHoursDetail: String?
)

data class TmCity(
    val name: String?
)

data class TmState(
    val name: String?,
    val stateCode: String?
)

data class TmCountry(
    val name: String?,
    val countryCode: String?
)

data class TmAddress(
    val line1: String?
)

data class TmLocation(
    val latitude: String?,
    val longitude: String?
)

data class TmAttraction(
    val name: String?,
    val url: String?,
    val images: List<TmImage>?
)

data class TmSeatmap(
    val staticUrl: String?
)


// ---------- AUTOCOMPLETE RESPONSE ----------

data class AutoCompleteResponse(
    @SerializedName("_embedded")
    val embedded: AutoCompleteEmbedded?
)

data class AutoCompleteEmbedded(
    val attractions: List<TmAttraction>?,
    val events: List<TmEvent>?,
    val venues: List<TmVenue>?
)


// ---------- EVENT DETAILS RESPONSE ----------
// Your /api/event/:id returns a single event object with the same fields as TmEvent
// We can just reuse TmEvent as the details model:

typealias EventDetailsResponse = TmEvent
