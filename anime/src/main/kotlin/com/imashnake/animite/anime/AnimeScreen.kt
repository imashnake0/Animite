package com.imashnake.animite.anime

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.imashnake.animite.api.anilist.sanitize.media.Media
import com.imashnake.animite.api.anilist.sanitize.media.Media.Season.Companion.sanitize
import com.imashnake.animite.api.anilist.sanitize.media.Media.Sort.Companion.sanitize
import com.imashnake.animite.api.anilist.sanitize.media.MediaList
import com.imashnake.animite.api.anilist.type.MediaType
import com.imashnake.animite.banner.BannerLayout
import com.imashnake.animite.banner.MountFuji
import com.imashnake.animite.core.resource.Resource
import com.imashnake.animite.core.ui.LocalPaddings
import com.imashnake.animite.core.ui.Paddings.Companion.ZERO
import com.imashnake.animite.core.ui.component.Chip
import com.imashnake.animite.core.ui.component.EmptyChip
import com.imashnake.animite.core.ui.component.LoadingMediaSmallRow
import com.imashnake.animite.core.ui.component.MediaCard
import com.imashnake.animite.core.ui.component.MediaSmallRow
import com.imashnake.animite.core.ui.ext.horizontalOnly
import com.imashnake.animite.core.ui.ext.rememberColorSchemeFor
import com.imashnake.animite.core.ui.layout.TranslucentStatusBarLayout
import com.imashnake.animite.media.ErrorMessage
import com.imashnake.animite.media.MediaPage
import com.imashnake.animite.media.ext.icon
import com.imashnake.animite.media.ext.orDefault
import com.imashnake.animite.media.ext.res
import com.imashnake.animite.media.ext.statusCode
import com.imashnake.animite.media.ext.title
import com.imashnake.animite.navigation.ExploreRoute
import com.imashnake.animite.navigation.SharedContentKey
import com.imashnake.animite.navigation.SharedContentKey.Component.Card
import com.imashnake.animite.navigation.SharedContentKey.Component.Image
import com.imashnake.animite.navigation.SharedContentKey.Component.Page
import org.jetbrains.compose.resources.stringResource
import com.imashnake.animite.navigation.R as navigationR

@Composable
@Suppress("LongMethod")
fun AnimeScreen(
    onNavigateToMediaItem: (MediaPage) -> Unit,
    onNavigateToExplore: (ExploreRoute) -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    useDarkTheme: Boolean,
    isAmoled: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    viewModel: AnimeViewModel = hiltViewModel(),
) {
    val insetPaddingValues = contentWindowInsets.asPaddingValues()
    val navigationComponentPaddingValues = when(LocalConfiguration.current.orientation) {
        Configuration.ORIENTATION_PORTRAIT -> PaddingValues(
            bottom = dimensionResource(navigationR.dimen.navigation_bar_height)
        )
        else -> PaddingValues(
            start = dimensionResource(navigationR.dimen.navigation_rail_width)
        )
    }
    val insetAndNavigationPaddingValues = insetPaddingValues + navigationComponentPaddingValues

    val lists by viewModel.orderedLists.collectAsState()

    var isRefreshing by remember { mutableStateOf(false) }
    val pullToRefreshState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refresh { isRefreshing = it } },
        state = pullToRefreshState,
    ) {
        TranslucentStatusBarLayout(scrollState) {
            Box(
                modifier = Modifier
                    .testTag(
                        if (lists.any { it is Resource.Success }) {
                            "home"
                        } else "home_loading"
                    )
                    .verticalScroll(scrollState)
            ) {
                BannerLayout(
                    banner = { bannerModifier ->
                        MountFuji(
                            header = stringResource(R.string.okaeri),
                            insetPaddingValues = insetPaddingValues,
                            navigationComponentPaddingValues = navigationComponentPaddingValues,
                            modifier = bannerModifier,
                        )
                    },
                    content = {
                        lists.fastForEachIndexed { index, resource ->
                            AnimatedContent(
                                targetState = resource,
                                transitionSpec = {
                                    fadeIn(tween(500, delayMillis = index * 100))
                                        .togetherWith(fadeOut(tween(500)))
                                },
                            ) {
                                when (it) {
                                    is Resource.Success -> {
                                        val animeRow = it.data
                                        if (animeRow.mediaList.list.isNotEmpty()) {
                                            AnimeRow(
                                                index = index,
                                                title = stringResource(animeRow.title),
                                                mediaList = animeRow.mediaList,
                                                onItemClicked = { media ->
                                                    onNavigateToMediaItem(
                                                        MediaPage(
                                                            id = media.id,
                                                            source = index.toString(),
                                                            mediaType = MediaType.ANIME.rawValue,
                                                        )
                                                    )
                                                },
                                                onNavigateToExplore = onNavigateToExplore,
                                                sharedTransitionScope = sharedTransitionScope,
                                                animatedVisibilityScope = animatedVisibilityScope,
                                                contentPadding = PaddingValues(
                                                    horizontal = LocalPaddings.current.large,
                                                    vertical = LocalPaddings.current.large / 2,
                                                ) + insetAndNavigationPaddingValues.horizontalOnly
                                            )
                                        }
                                    }

                                    is Resource.Loading -> {
                                        LoadingMediaSmallRow(
                                            count = 10,
                                            imageHeight = 200.dp,
                                            cardWidth = 140.dp,
                                            contentPadding = PaddingValues(
                                                horizontal = LocalPaddings.current.large,
                                                vertical = LocalPaddings.current.large / 2,
                                            ) + insetAndNavigationPaddingValues.horizontalOnly
                                        )
                                    }
                                    is Resource.Error -> {
                                        MaterialTheme(
                                            colorScheme = rememberColorSchemeFor(
                                                color = MaterialTheme.colorScheme.error.toArgb(),
                                                useDarkTheme = useDarkTheme,
                                                isAmoled = isAmoled
                                            )
                                        ) {
                                            LoadingMediaSmallRow(
                                                count = 10,
                                                imageHeight = 200.dp,
                                                cardWidth = 140.dp,
                                                contentPadding = PaddingValues(
                                                    horizontal = LocalPaddings.current.large,
                                                    vertical = LocalPaddings.current.large / 2,
                                                ) + insetAndNavigationPaddingValues.horizontalOnly
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                    contentPadding = PaddingValues(
                        top = LocalPaddings.current.large / 2,
                        bottom = LocalPaddings.current.large / 2 +
                                insetAndNavigationPaddingValues.calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                )
            }

            AnimatedVisibility(
                visible = !sharedTransitionScope.isTransitionActive && lists.any { it is Resource.Error },
                enter = fadeIn(tween(durationMillis = 500)) +
                        slideInVertically(tween(durationMillis = 500)) { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                MaterialTheme(
                    colorScheme = rememberColorSchemeFor(
                        color = MaterialTheme.colorScheme.error.toArgb(),
                        useDarkTheme = useDarkTheme,
                        isAmoled = isAmoled
                    )
                ) {
                    // TODO: This chooses the first error, we need to somehow let all errors propagate.
                    val throwable =
                        lists.firstOrNull { it is Resource.Error }?.throwable.orDefault()
                    val isPortrait = LocalConfiguration.current.orientation ==
                            Configuration.ORIENTATION_PORTRAIT
                    ErrorMessage(
                        code = throwable.statusCode,
                        title = stringResource(throwable.title),
                        message = throwable.message,
                        onRetry = { viewModel.refresh { isRefreshing = it } },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(
                                bottom = if (isPortrait) {
                                    dimensionResource(navigationR.dimen.navigation_bar_height)
                                } else {
                                    ZERO
                                } + LocalPaddings.current.medium
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimeRow(
    index: Int,
    title: String,
    mediaList: MediaList,
    onItemClicked: (Media.Small) -> Unit,
    onNavigateToExplore: (ExploreRoute) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    val haptic = LocalHapticFeedback.current
    MediaSmallRow(
        title = title,
        mediaList = mediaList.list,
        contextChip = { onListClick ->
            val season = mediaList.filterStrategy.season?.sanitize()
            val year = mediaList.filterStrategy.year
            if (season != null && year != null) {
                Chip(
                    color = MaterialTheme.colorScheme.primary,
                    icon = ImageVector.vectorResource(season.icon),
                    text = listOf(stringResource(season.res), year).joinToString(separator = " "),
                    onClick = onListClick
                )
            } else {
                EmptyChip()
            }
        },
        onListClick = {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            val sort = mediaList.filterStrategy.sort.singleOrNull()?.sanitize()
            onNavigateToExplore(
                ExploreRoute(
                    mediaType = MediaType.ANIME.name,
                    sortName = sort?.first?.name,
                    isDescending = sort?.second,
                    season = mediaList.filterStrategy.season?.name,
                    year = mediaList.filterStrategy.year,
                    genre = mediaList.filterStrategy.genre
                )
            )
        },
        contentPadding = contentPadding,
        modifier = modifier.clip(RoundedCornerShape(LocalPaddings.current.large))
    ) { _, media ->
        with(sharedTransitionScope) {
            MediaCard(
                image = media.coverImage,
                tag = null,
                label = media.title,
                onClick = { onItemClicked(media) },
                modifier = Modifier
                    .testTag("media_card")
                    .animateItem()
                    .sharedBounds(
                        sharedContentState = rememberSharedContentState(
                            SharedContentKey(
                                id = media.id,
                                source = index.toString(),
                                sharedComponents = Card to Page,
                            )
                        ),
                        animatedVisibilityScope = animatedVisibilityScope,
                        enter = fadeIn(tween(500)),
                        exit = fadeOut(tween(500)),
                        resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                    ),
                imageModifier = Modifier.sharedBounds(
                    rememberSharedContentState(
                        SharedContentKey(
                            id = media.id,
                            source = index.toString(),
                            sharedComponents = Image to Image,
                        )
                    ),
                    animatedVisibilityScope,
                ),
                textModifier = Modifier.skipToLookaheadSize(),
            )
        }
    }
}
