package com.example.caughtup.data

// "Dto" = Data Transfer Object — these classes exist purely to mirror TMDB's raw JSON
// shape. They're deliberately kept separate from MovieDetail/ShowDetail/etc: those are
// OUR app's models, these are THEIR API's models. MovieRepository.kt/ShowRepository.kt
// are the only places that convert between the two. Field names match TMDB's JSON keys
// exactly (snake_case) since Gson maps JSON keys to property names automatically —
// don't rename these.

// ---------- Movies ----------

data class TmdbMovieDto(
    val id: Int,
    val title: String,
    val overview: String,
    val release_date: String?,
    val runtime: Int?,
    val vote_average: Double,
    val genres: List<TmdbGenreDto>,
    val poster_path: String?,
    val backdrop_path: String?
)

data class TmdbMovieSearchResponse(
    val results: List<TmdbMovieSummaryDto>
)

data class TmdbMovieSummaryDto(
    val id: Int,
    val title: String,
    val poster_path: String?,
    val release_date: String?
)

// ---------- Shared ----------

data class TmdbGenreDto(
    val id: Int,
    val name: String
)

data class TmdbCreditsDto(
    val cast: List<TmdbCastDto>
)

data class TmdbCastDto(
    val name: String,
    val profile_path: String?
)

// ---------- TV Shows ----------

data class TmdbTvDto(
    val id: Int,
    val name: String,
    val overview: String,
    val vote_average: Double,
    val number_of_seasons: Int,
    val number_of_episodes: Int,
    val genres: List<TmdbGenreDto>,
    val poster_path: String?,
    val backdrop_path: String?,
    val networks: List<TmdbNetworkDto>
)

data class TmdbNetworkDto(
    val id: Int,
    val name: String
)

// One season's worth of episodes — TMDB only gives you episode details nested under
// a season lookup, there's no direct /episode/{n} endpoint without the season number.
data class TmdbSeasonDto(
    val season_number: Int,
    val episodes: List<TmdbEpisodeSummaryDto>
)

data class TmdbEpisodeSummaryDto(
    val episode_number: Int,
    val name: String,
    val overview: String,
    val air_date: String?,
    val vote_average: Double,
    val runtime: Int?,
    val still_path: String?
)

data class TmdbTvDiscoverResponse(
    val results: List<TmdbTvSummaryDto>
)

data class TmdbTvSummaryDto(
    val id: Int,
    val name: String,
    val poster_path: String?,
    val first_air_date: String?
)


// search/multi mixes movies, shows and people. media_type says which one each is.
// Movies use title/release_date; shows use name/first_air_date.
data class TmdbMultiSearchResponse(val results: List<TmdbMultiResultDto>)

data class TmdbMultiResultDto(
    val id: Int,
    val media_type: String,
    val title: String?,
    val name: String?,
    val poster_path: String?,
    val release_date: String?,
    val first_air_date: String?
)