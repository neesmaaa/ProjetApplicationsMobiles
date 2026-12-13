package ca.cgodin.p56.data.api

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

// "meals" doit rester ainsi : c'est le nom envoyé par l'API
@Serializable
data class ReponseRepas(val meals: List<Map<String, String?>>? = null)

interface RepasApi {
    @GET("filter.php")
    suspend fun parCategorie(@Query("c") categorie: String): ReponseRepas

    @GET("lookup.php")
    suspend fun detail(@Query("i") id: String): ReponseRepas
}

fun creerRepasApi(): RepasApi {
    val json = Json { ignoreUnknownKeys = true }
    return Retrofit.Builder()
        .baseUrl("https://www.themealdb.com/api/json/v1/1/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(RepasApi::class.java)
}