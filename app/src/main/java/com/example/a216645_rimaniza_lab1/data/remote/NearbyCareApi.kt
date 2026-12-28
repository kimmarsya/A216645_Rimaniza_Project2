package com.example.a216645_rimaniza_lab1.data.remote

import com.example.a216645_rimaniza_lab1.BuildConfig
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.*

interface NearbyCareApi {

    @GET("v2/places")
    suspend fun findFacilities(
        @Query("categories") categories: String,
        @Query("filter") filter: String,
        @Query("bias") bias: String,
        @Query("limit") limit: Int,
        @Query("apiKey") apiKey: String
    ): GeoapifyResponse
}

data class GeoapifyResponse(
    @SerializedName("features")
    val features: List<GeoapifyFeature>?
)

data class GeoapifyFeature(
    @SerializedName("properties")
    val properties: GeoapifyProperties?
)

data class GeoapifyProperties(
    @SerializedName("place_id")
    val placeId: String?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("lat")
    val latitude: Double?,

    @SerializedName("lon")
    val longitude: Double?,

    @SerializedName("categories")
    val categories: List<String>?
)

data class CareFacility(
    val id: String,
    val name: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double
)

object NearbyCareRepository {

    const val RADIUS_METRES = 5000

    private val api: NearbyCareApi by lazy {

        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.geoapify.com/")
            .client(client)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(NearbyCareApi::class.java)
    }

    fun buildFilter(
        latitude: Double,
        longitude: Double
    ): String {

        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)

        val lat = String.format(
            Locale.US, "%.3f", latitude
        )

        val lon = String.format(
            Locale.US, "%.3f", longitude
        )

        return "circle:$lon,$lat,$RADIUS_METRES"
    }

    suspend fun findNearby(
        latitude: Double,
        longitude: Double
    ): List<CareFacility> {

        check(BuildConfig.GEOAPIFY_API_KEY.isNotBlank()) {
            "Geoapify API key is missing."
        }

        val lat = String.format(
            Locale.US, "%.3f", latitude
        )

        val lon = String.format(
            Locale.US, "%.3f", longitude
        )

        val response = api.findFacilities(
            categories = "healthcare.clinic_or_praxis," +
                    "healthcare.hospital," +
                    "healthcare.pharmacy",

            filter = buildFilter(latitude, longitude),

            bias = "proximity:$lon,$lat",

            limit = 60,

            apiKey = BuildConfig.GEOAPIFY_API_KEY
        )

        val features = response.features
            ?: error("The map service returned no result.")

        return features.mapNotNull { feature ->

            val place = feature.properties
                ?: return@mapNotNull null

            val placeLat = place.latitude
                ?: return@mapNotNull null

            val placeLon = place.longitude
                ?: return@mapNotNull null

            val categories = place.categories.orEmpty()

            val category = when {

                categories.any {
                    it.startsWith("healthcare.hospital")
                } -> "Hospital"

                categories.any {
                    it.startsWith("healthcare.pharmacy")
                } -> "Pharmacy"

                categories.any {
                    it.startsWith("healthcare.clinic_or_praxis")
                } -> "Clinic"

                else -> return@mapNotNull null
            }

            CareFacility(
                id = place.placeId
                    ?: "$placeLat-$placeLon",

                name = place.name
                    ?.takeIf { it.isNotBlank() }
                    ?: "Unnamed $category",

                category = category,

                latitude = placeLat,

                longitude = placeLon,

                distanceKm = distanceKm(
                    latitude,
                    longitude,
                    placeLat,
                    placeLon
                )
            )

        }.distinctBy { it.id }
            .sortedBy { it.distanceKm }
    }
}

fun distanceKm(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {

    val deltaLat = Math.toRadians(lat2 - lat1)
    val deltaLon = Math.toRadians(lon2 - lon1)

    val a = sin(deltaLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) *
            cos(Math.toRadians(lat2)) *
            sin(deltaLon / 2).pow(2)

    return 6371.0 * 2 * asin(
        sqrt(a.coerceIn(0.0, 1.0))
    )
}