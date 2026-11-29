package com.example.songwiki.data

/**
 * Data Transfer Object (DTO) representing the JSON response from the Lyrics.ovh API.
 * Gson automatically maps the "lyrics" JSON field to this property.
 */
data class LyricsResponse(
    val lyrics: String?
)