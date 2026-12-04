package com.decloudius.filmawan.domain.model

data class MovieDetail(
    val id: Int,
    val title: String,
    val overview: String?,
    val posterUrl: String?,
    val backdropUrl: String?,
    val releaseDate: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val genres: List<Genre>,
    val cast: List<CastMember>,
    val director: String?,
    val videos: List<Video>,
) {
    val releaseYear: String? get() = releaseDate?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }
    val trailer: Video? get() = videos.filter { it.isTrailer }.sortedByDescending { it.official }.firstOrNull()
}

data class CastMember(val id: Int, val name: String, val character: String?, val profileUrl: String?, val order: Int)
data class Video(val id: String, val key: String, val name: String, val site: String, val type: String, val official: Boolean) {
    val isTrailer: Boolean get() = site.equals("YouTube", true) && type.equals("Trailer", true) && key.isNotBlank()
}
data class Review(val id: String, val author: String, val rating: Double?, val date: String?, val content: String, val avatarUrl: String?)
data class ReviewsPage(val page: Int, val totalPages: Int, val reviews: List<Review>)
