package com.example.a216645_rimaniza_lab1.data.remote

import android.text.Html
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import org.xmlpull.v1.XmlPullParser
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query
import java.net.URI

data class HealthArticle(
    val title: String,
    val summary: String,
    val url: String,
    val fullSummary: String = ""
)

// MedlinePlus REST API
interface MedlinePlusApi {

    @GET("ws/query")
    suspend fun searchArticles(
        @Query("term") term: String,
        @Query("db") database: String = "healthTopics",
        @Query("retmax") limit: Int = 10,
        @Query("rettype") type: String = "brief",
        @Query("tool") tool: String = "lunacycle"
    ): ResponseBody
}

object HealthLibraryRepository {

    private val api: MedlinePlusApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://wsearch.nlm.nih.gov/")
            .build()
            .create(MedlinePlusApi::class.java)
    }

    private data class CachedArticles(
        val timestamp: Long,
        val articles: List<HealthArticle>
    )

    private val cache = mutableMapOf<String, CachedArticles>()

    suspend fun searchArticles(
        keyword: String
    ): List<HealthArticle> = withContext(Dispatchers.IO) {

        val query = keyword.trim()

        val cached = synchronized(cache) {
            cache[query]
        }

        if (
            cached != null &&
            System.currentTimeMillis() - cached.timestamp <
            12 * 60 * 60 * 1000L
        ) {
            return@withContext cached.articles
        }

        val articles = api.searchArticles(query).use {
            parseArticles(it)
        }

        synchronized(cache) {
            cache[query] = CachedArticles(
                System.currentTimeMillis(),
                articles
            )
        }

        articles
    }

    private fun parseArticles(
        response: ResponseBody
    ): List<HealthArticle> {

        val articles = mutableListOf<HealthArticle>()

        val parser = Xml.newPullParser()

        parser.setInput(response.byteStream(), null)

        var title = ""
        var summary = ""
        var url = ""
        var fullSummary = ""

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {

            when (parser.eventType) {

                XmlPullParser.START_TAG -> {

                    when (parser.name) {

                        "document" -> {
                            title = ""
                            summary = ""
                            fullSummary = ""

                            url = parser.getAttributeValue(
                                null,
                                "url"
                            ).orEmpty()
                        }

                        "content" -> {

                            val name = parser.getAttributeValue(
                                null,
                                "name"
                            )

                            when (name?.lowercase()) {

                                "title" -> {
                                    title = readContent(parser)
                                }

                                "snippet" -> {
                                    summary = readContent(parser)
                                }

                                "fullsummary" -> {
                                    fullSummary = readContent(parser)
                                }
                            }
                        }

                        "error" -> {
                            error("Health information is unavailable.")
                        }
                    }
                }

                XmlPullParser.END_TAG -> {

                    if (parser.name == "document") {

                        if (
                            title.isNotBlank() &&
                            isTrustedUrl(url)
                        ) {

                            articles.add(
                                HealthArticle(
                                    title = title,
                                    summary = summary,
                                    url = url,
                                    fullSummary = fullSummary
                                )
                            )
                        }
                    }
                }
            }

            parser.next()
        }

        return articles.distinctBy { it.url }
    }

    private fun readContent(
        parser: XmlPullParser
    ): String {

        val depth = parser.depth
        val content = StringBuilder()

        while (true) {

            val event = parser.next()

            if (
                event == XmlPullParser.END_DOCUMENT ||
                (event == XmlPullParser.END_TAG &&
                        parser.depth == depth)
            ) {
                break
            }

            if (event == XmlPullParser.TEXT) {
                content.append(parser.text)
            }
        }

        return Html.fromHtml(
            content.toString(),
            Html.FROM_HTML_MODE_LEGACY
        ).toString()
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun isTrustedUrl(url: String): Boolean {

        return runCatching {

            val uri = URI(url)

            uri.scheme == "https" &&
                    uri.host in listOf(
                "medlineplus.gov",
                "www.medlineplus.gov"
            )

        }.getOrDefault(false)
    }
}