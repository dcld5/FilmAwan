package com.decloudius.filmawan.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("title") val title: String = "",
    @SerialName("overview") val overview: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Int = 0,
    @SerialName("genres") val genres: List<GenreDto> = emptyList(),
    @SerialName("credits") val credits: CreditsDto? = null,
    @SerialName("videos") val videos: VideosResponseDto? = null,
)

@Serializable
data class CreditsDto(
    @SerialName("cast") val cast: List<CastMemberDto> = emptyList(),
    @SerialName("crew") val crew: List<CrewMemberDto> = emptyList(),
)

@Serializable
data class CastMemberDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("name") val name: String = "",
    @SerialName("character") val character: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
    @SerialName("order") val order: Int = 0,
)

@Serializable
data class CrewMemberDto(
    @SerialName("id") val id: Int = 0,
    @SerialName("name") val name: String = "",
    @SerialName("job") val job: String? = null,
)

@Serializable
data class VideosResponseDto(
    @SerialName("results") val results: List<VideoDto> = emptyList(),
)

@Serializable
data class VideoDto(
    @SerialName("id") val id: String = "",
    @SerialName("key") val key: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("site") val site: String = "",
    @SerialName("type") val type: String = "",
    @SerialName("official") val official: Boolean = false,
)

@Serializable
data class ReviewsResponseDto(
    @SerialName("page") val page: Int = 1,
    @SerialName("results") val results: List<ReviewDto> = emptyList(),
    @SerialName("total_pages") val totalPages: Int = 0,
    @SerialName("total_results") val totalResults: Int = 0,
)

@Serializable
data class ReviewDto(
    @SerialName("id") val id: String = "",
    @SerialName("author") val author: String = "",
    @SerialName("author_details") val authorDetails: ReviewAuthorDetailsDto? = null,
    @SerialName("content") val content: String = "",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("url") val url: String? = null,
)

@Serializable
data class ReviewAuthorDetailsDto(
    @SerialName("name") val name: String? = null,
    @SerialName("username") val username: String? = null,
    @SerialName("avatar_path") val avatarPath: String? = null,
    @SerialName("rating") val rating: Double? = null,
)
