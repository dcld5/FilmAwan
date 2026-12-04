package com.decloudius.filmawan.domain.model

enum class MovieSort(
    val apiValue: String,
    val isRatingSort: Boolean = false,
) {
    POPULARITY_DESC("popularity.desc"),
    POPULARITY_ASC("popularity.asc"),
    RATING_DESC("vote_average.desc", isRatingSort = true),
    RATING_ASC("vote_average.asc", isRatingSort = true),
    RELEASE_DATE_DESC("primary_release_date.desc"),
    RELEASE_DATE_ASC("primary_release_date.asc"),
    TITLE_ASC("original_title.asc"),
    TITLE_DESC("original_title.desc"),
    REVENUE_DESC("revenue.desc"),
    REVENUE_ASC("revenue.asc"),
    ;

    companion object {
        val DEFAULT = POPULARITY_DESC
        const val RATING_MIN_VOTE_COUNT = 100
    }
}
