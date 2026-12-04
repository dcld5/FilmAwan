package com.decloudius.filmawan.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.decloudius.filmawan.R
import com.decloudius.filmawan.domain.model.MovieDetail
import com.decloudius.filmawan.domain.model.Review
import com.decloudius.filmawan.presentation.common.EmptyState
import com.decloudius.filmawan.presentation.common.ErrorState
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MovieDetailRoute(
    onBack: () -> Unit,
    onWatchTrailer: (Int) -> Unit = {},
    viewModel: MovieDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MovieDetailScreen(
        uiState = state,
        onBack = onBack,
        onRetryDetail = viewModel::refreshDetail,
        onRetryReviews = viewModel::retryReviews,
        onLoadMoreReviews = viewModel::loadNextReviews,
        onWatchTrailer = onWatchTrailer,
    )
}

@Composable
fun MovieDetailScreen(
    uiState: MovieDetailUiState,
    onBack: () -> Unit,
    onRetryDetail: () -> Unit,
    onRetryReviews: () -> Unit,
    onLoadMoreReviews: () -> Unit,
    onWatchTrailer: (Int) -> Unit = {},
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        when (val detail = uiState.detailState) {
            DetailLoadState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            is DetailLoadState.Error -> ErrorState(
                icon = Icons.Default.ErrorOutline,
                message = detail.message,
                retryLabel = stringResource(R.string.action_retry),
                onRetry = onRetryDetail,
                modifier = Modifier.fillMaxSize().padding(padding),
            )

            is DetailLoadState.Success -> DetailContent(
                detail = detail.detail,
                state = uiState,
                onRetryReviews = onRetryReviews,
                onLoadMore = onLoadMoreReviews,
                onWatchTrailer = onWatchTrailer,
                modifier = Modifier.fillMaxSize().padding(padding),
            )
        }
    }
}

@Composable
private fun DetailContent(
    detail: MovieDetail,
    state: MovieDetailUiState,
    onRetryReviews: () -> Unit,
    onLoadMore: () -> Unit,
    onWatchTrailer: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            DetailHeader(
                detail = detail,
                onWatchTrailer = detail.trailer?.let { { onWatchTrailer(detail.id) } },
            )
        }
        item { SectionTitle(stringResource(R.string.detail_synopsis)) }
        item { Synopsis(detail.overview) }
        item { SectionTitle(stringResource(R.string.detail_reviews)) }
        when {
            state.reviewsLoading -> item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }
            }

            state.reviewsError != null && state.reviews.isEmpty() -> item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(state.reviewsError, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onRetryReviews) { Text(stringResource(R.string.action_retry)) }
                }
            }

            state.reviews.isEmpty() -> item {
                EmptyState(
                    icon = Icons.Default.ErrorOutline,
                    title = stringResource(R.string.detail_no_reviews),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            else -> {
                items(state.reviews, key = { it.id }) { ReviewItem(it) }
                if (state.reviewsError != null) item {
                    TextButton(onClick = onRetryReviews) { Text(stringResource(R.string.action_retry)) }
                }
                if (state.reviewsAppending) item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.padding(12.dp))
                    }
                }
                if (state.canLoadMoreReviews) item {
                    LaunchedEffect(state.reviewPage) { onLoadMore() }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun DetailHeader(detail: MovieDetail, onWatchTrailer: (() -> Unit)?) {
    val placeholderColor = MaterialTheme.colorScheme.surfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(MaterialTheme.shapes.large)
                .background(placeholderColor),
        ) {
            GlideImage(
                model = detail.backdropUrl ?: detail.posterUrl,
                contentDescription = stringResource(R.string.detail_artwork_cd, detail.title),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                loading = placeholder(ColorPainter(placeholderColor)),
                failure = placeholder(ColorPainter(placeholderColor)),
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.05f),
                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.65f),
                        ),
                    ),
                ),
            )
            if (onWatchTrailer != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(56.dp)
                        .semantics {
                            role = Role.Button
                        }
                        .clickable(onClick = onWatchTrailer),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = 6.dp,
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.detail_play_trailer_cd),
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }

        Text(
            text = "${detail.title}${detail.releaseYear?.let { " ($it)" }.orEmpty()}",
            style = MaterialTheme.typography.headlineMedium,
        )
        if (detail.director != null) {
            Text(
                text = stringResource(R.string.detail_director, detail.director),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                detail.releaseDate?.takeIf { it.isNotBlank() }?.let {
                    MetadataItem(
                        icon = Icons.Default.CalendarMonth,
                        label = stringResource(R.string.detail_release_date),
                        value = it,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                MetadataItem(
                    icon = Icons.Default.Star,
                    label = stringResource(R.string.detail_score_label),
                    value = stringResource(R.string.detail_score_value, detail.voteAverage, detail.voteCount),
                    iconTint = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
        if (detail.genres.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                detail.genres.forEach { genre ->
                    AssistChip(onClick = {}, label = { Text(genre.name) })
                }
            }
        }
        if (detail.cast.isNotEmpty()) {
            Text(
                text = stringResource(R.string.detail_cast, detail.cast.take(8).joinToString { it.name }),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MetadataItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    iconTint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = iconTint)
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Synopsis(overview: String?) {
    var expanded by remember(overview) { mutableStateOf(false) }
    val text = overview?.takeIf(String::isNotBlank)
    if (text == null) {
        Text(
            text = stringResource(R.string.detail_no_synopsis),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
        )
        if (text.length > 220) {
            TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(0.dp)) {
                Text(stringResource(if (expanded) R.string.detail_read_less else R.string.detail_read_more))
            }
        }
    }
}

@Composable
private fun ReviewItem(review: Review) {
    var expanded by remember(review.id) { mutableStateOf(false) }
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = review.author.ifBlank { stringResource(R.string.detail_unknown_author) },
                    style = MaterialTheme.typography.titleMedium,
                )
                review.rating?.let {
                    Text(
                        text = stringResource(R.string.detail_review_rating, it),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
            review.date?.let {
                Text(
                    text = formatDate(it),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = review.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (expanded) Int.MAX_VALUE else 5,
                overflow = TextOverflow.Ellipsis,
            )
            if (review.content.length > 280) {
                TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(0.dp)) {
                    Text(stringResource(if (expanded) R.string.detail_read_less else R.string.detail_read_more))
                }
            }
        }
    }
}

private fun formatDate(value: String): String = try {
    val input = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    val date = input.parse(value)
    date?.let { DateFormat.getDateInstance(DateFormat.MEDIUM).format(it) } ?: value.take(10)
} catch (_: Exception) {
    value.take(10)
}
