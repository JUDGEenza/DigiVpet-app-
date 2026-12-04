package com.example.data.remote

import com.example.model.DigimonSpecies
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class DigimonApiImage(
    val href: String = "",
    val transparent: Boolean = false
)

@JsonClass(generateAdapter = true)
data class DigimonApiDescription(
    val origin: String = "",
    val language: String = "",
    val description: String = ""
)

@JsonClass(generateAdapter = true)
data class DigimonApiNamedRef(
    val id: Int = 0,
    val name: String = "",
    val href: String = ""
)

@JsonClass(generateAdapter = true)
data class DigimonApiDetailResponse(
    val id: Int = 0,
    val name: String = "",
    val xAntibody: Boolean = false,
    val releaseDate: String? = null,
    val images: List<DigimonApiImage> = emptyList(),
    val descriptions: List<DigimonApiDescription> = emptyList(),
    val fields: List<DigimonApiNamedRef> = emptyList(),
    val levels: List<DigimonApiNamedRef> = emptyList(),
    val types: List<DigimonApiNamedRef> = emptyList(),
    val attributes: List<DigimonApiNamedRef> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DigimonApiSearchItem(
    val id: Int = 0,
    val name: String = "",
    val href: String = "",
    val image: String = ""
)

@JsonClass(generateAdapter = true)
data class DigimonApiSearchResponse(
    val content: List<DigimonApiSearchItem> = emptyList()
)

interface DigimonShowApiService {
    @GET("digimon/{name}")
    suspend fun getDigimonByName(@Path("name") name: String): DigimonApiDetailResponse

    @GET("digimon")
    suspend fun searchDigimon(@Query("name") name: String): DigimonApiSearchResponse
}

data class ShowBioProfile(
    val speciesId: String,
    val apiName: String,
    val artworkUrl: String?,
    val releaseYear: String?,
    val referenceDescription: String?,
    val fields: List<String>,
    val loadedFromNetwork: Boolean
)

class DigimonShowBioRepository {
    private val cache = ConcurrentHashMap<String, ShowBioProfile>()

    private val api: DigimonShowApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://digi-api.com/api/v1/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(DigimonShowApiService::class.java)
    }

    private val apiAliases: Map<String, List<String>> = mapOf(
        "tyrannomon" to listOf("Tyrannomon", "Tyranomon"),
        "growlmon" to listOf("Growlmon", "Growmon"),
        "magnaangemon" to listOf("MagnaAngemon", "HolyAngemon"),
        "megakabuterimon" to listOf("MegaKabuterimon", "AtlurKabuterimon"),
        "wargrowlmon" to listOf("WarGrowlmon", "MegaloGrowmon"),
        "herculeskabuterimon" to listOf("HerculesKabuterimon", "HerakleKabuterimon"),
        "gallantmon" to listOf("Gallantmon", "Dukemon"),
        "machinedramon" to listOf("Machinedramon", "Mugendramon"),
        "omnimon" to listOf("Omnimon", "Omegamon")
    )

    suspend fun fetchShowProfile(species: DigimonSpecies): ShowBioProfile = withContext(Dispatchers.IO) {
        cache[species.id]?.let { return@withContext it }

        val candidates = apiAliases[species.id] ?: listOf(species.name)
        var detail: DigimonApiDetailResponse? = null

        for (candidate in candidates) {
            detail = runCatching { api.getDigimonByName(candidate) }
                .recoverCatching { err ->
                    if (err is HttpException && err.code() == 404) {
                        val searchHit = api.searchDigimon(candidate).content.firstOrNull()
                        if (searchHit != null && searchHit.name.isNotBlank()) {
                            api.getDigimonByName(searchHit.name)
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                }
                .getOrNull()
            if (detail != null) break
        }

        if (detail != null) {
            val englishDesc = detail.descriptions
                .firstOrNull { it.language.startsWith("en", ignoreCase = true) && it.description.isNotBlank() }
                ?.description
                ?.trim()
                ?: detail.descriptions.firstOrNull { it.description.isNotBlank() }?.description?.trim()

            val imageUrl = detail.images.firstOrNull { it.href.isNotBlank() }?.href
                ?: "https://digi-api.com/images/digimon/w/${detail.name.replace(" ", "_")}.png"

            val profile = ShowBioProfile(
                speciesId = species.id,
                apiName = detail.name.ifBlank { species.name },
                artworkUrl = imageUrl,
                releaseYear = detail.releaseDate?.takeIf { it.isNotBlank() },
                referenceDescription = englishDesc,
                fields = detail.fields.mapNotNull { it.name.takeIf(String::isNotBlank) }.distinct(),
                loadedFromNetwork = true
            )
            cache[species.id] = profile
            return@withContext profile
        }

        val fallbackCandidate = candidates.last()
        ShowBioProfile(
            speciesId = species.id,
            apiName = species.name,
            artworkUrl = "https://digi-api.com/images/digimon/w/${fallbackCandidate}.png",
            releaseYear = null,
            referenceDescription = null,
            fields = emptyList(),
            loadedFromNetwork = false
        )
    }

    fun clearCacheFor(speciesId: String) {
        cache.remove(speciesId)
    }
}
