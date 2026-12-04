package com.decloudius.filmawan.data.mapper

import com.decloudius.filmawan.data.remote.dto.GenreDto
import com.decloudius.filmawan.domain.model.Genre

fun GenreDto.toDomain(): Genre = Genre(
    id = id,
    name = name,
)
