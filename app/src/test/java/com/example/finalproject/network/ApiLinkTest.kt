package com.example.finalproject.network

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ApiLinkTest {
    @Test
    fun deserializedLinksGenerateMissingIdsAndSkipMissingUrls() {
        val response = Gson().fromJson(
            """{"links":[{"url":"https://example.com"},{"id":"saved","url":"https://example.org"},{"id":"invalid"}]}""",
            LinksResponse::class.java
        )
        val (missingId, providedId, missingUrl) = requireNotNull(response.links)

        assertNotNull(missingId?.toLink()?.id)
        assertEquals("saved", providedId?.toLink()?.id)
        assertNull(missingUrl?.toLink())
    }
}
