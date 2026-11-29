package com.example.wordreview

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class DictionaryApi {
    suspend fun fetchDefinition(word: String): String =
        withContext(Dispatchers.IO) {
            require(word.matches(Regex("[a-zA-Z]+"))) {
                "Expected a single English word."
            }

            val url = URL("https://api.dictionaryapi.dev/api/v2/entries/en/$word")
            val connection = url.openConnection() as HttpURLConnection

            try {
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000

                val status = connection.responseCode
                if (status != HttpURLConnection.HTTP_OK) {
                    throw IOException("Dictionary request failed: HTTP $status")
                }

                val body = connection.inputStream.bufferedReader().use {
                    it.readText()
                }

                JSONArray(body)
                    .getJSONObject(0)
                    .getJSONArray("meanings")
                    .getJSONObject(0)
                    .getJSONArray("definitions")
                    .getJSONObject(0)
                    .getString("definition")
            } finally {
                connection.disconnect()
            }
        }
}