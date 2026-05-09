package si.um.feri.plantpalapp.network

import retrofit2.http.GET
import retrofit2.http.Path

data class WikipediaSummary(
    val title: String = "",
    val extract: String = "",
    val thumbnail: WikiThumbnail? = null,
    val content_urls: WikiContentUrls? = null
)

data class WikiThumbnail(
    val source: String = "",
    val width: Int = 0,
    val height: Int = 0
)

data class WikiContentUrls(
    val desktop: WikiUrl? = null
)

data class WikiUrl(
    val page: String = ""
)

interface WikipediaApiService {
    @GET("page/summary/{title}")
    suspend fun getPlantSummary(
        @Path("title") title: String
    ): WikipediaSummary
}
