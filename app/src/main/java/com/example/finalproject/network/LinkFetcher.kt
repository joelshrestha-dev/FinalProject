package com.example.finalproject.network

import android.graphics.Bitmap
import com.example.finalproject.data.model.Link
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.create
import java.io.InputStream

interface ILinkFetcher {
    suspend fun fetchLinks(): List<Link>

    suspend fun fetchIcon(url: String):Bitmap?
}

data class LinksResponse(val links: List<ApiLink?>?)

data class ApiLink(val id: String?, val url: String?) {
    fun toLink(): Link? {
        val linkUrl = url?.takeIf { it.isNotBlank() } ?: return null
        val linkId = id?.takeIf { it.isNotBlank() }
        return if (linkId == null) Link(url = linkUrl) else Link(id = linkId, url = linkUrl)
    }
}

interface LinkApi {
    @GET("links")
    suspend fun getLinks(): LinksResponse
}


class LinkFetcher: ILinkFetcher {
    private val URL = "https://43ez8vr7otos.fake-api.dev/" // TODO - use the fake api dev to make a custom api instead of a local one

    private val _linkApi: LinkApi

    init {
        _linkApi = Retrofit.Builder()
            .baseUrl(URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LinkApi::class.java)
    }

    private suspend fun fetchBytes(url: String): InputStream? {
        TODO("Implement fetchBytes")
    }

    override suspend fun fetchLinks(): List<Link> {
        try{
            return withContext(Dispatchers.IO) {
                _linkApi.getLinks().links.orEmpty().mapNotNull { it?.toLink() }
            }
        } catch (e: Exception) {
            return listOf(
                Link(url = "Error:  " + e.toString())
            )
        }
    }

    override suspend fun fetchIcon(url: String): Bitmap? {
        TODO("Not yet implemented")
    }
}
