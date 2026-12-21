package com.imashnake.animite.media

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_SEND
import android.os.Environment
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.imashnake.animite.api.anilist.AnilistMediaRepository
import com.imashnake.animite.api.anilist.AnilistUserRepository
import com.imashnake.animite.api.anilist.EntryUpdateParams
import com.imashnake.animite.api.anilist.sanitize.media.Media
import com.imashnake.animite.api.anilist.sanitize.settings.Prefs
import com.imashnake.animite.api.anilist.type.MediaType
import com.imashnake.animite.api.anilist.type.ScoreFormat
import com.imashnake.animite.api.preferences.PreferencesRepository
import com.imashnake.animite.core.resource.Resource
import com.imashnake.animite.core.resource.Resource.Companion.asResource
import com.imashnake.animite.core.ui.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class MediaPageViewModel @Inject constructor(
    private val mediaRepository: AnilistMediaRepository,
    private val userRepository: AnilistUserRepository,
    preferencesRepository: PreferencesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val navArgs = savedStateHandle.toRoute<MediaPage>()

    private val refreshTrigger = MutableSharedFlow<Unit>()
    var useNetwork = false

    val source = savedStateHandle.getStateFlow(Constants.SOURCE, navArgs.source)
    val id = savedStateHandle.getStateFlow(Constants.ID, navArgs.id)

    val listSize = preferencesRepository.listSize.filterNotNull().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = 10
    )

    val prefs = combine(
        flow = preferencesRepository.scoreFormat
            .filterNotNull()
            .map { ScoreFormat.safeValueOf(it) },
        flow2 = preferencesRepository.language.filterNotNull(),
        flow3 = preferencesRepository.listSize.filterNotNull(),
        transform = { scoreFormat, language, listSize ->
            Prefs(
                language = Media.Language.valueOf(language),
                listSize = listSize,
                scoreFormat = scoreFormat
            )
        }
    )

    val isLoggedIn = preferencesRepository
        .accessToken
        .map { !it.isNullOrEmpty() }

    val media = combine(
        flow = refreshTrigger.onStart { emit(Unit) },
        flow2 = prefs,
        transform = ::Pair
    ).flatMapLatest { (_, prefs) ->
        mediaRepository.fetchMedia(
            id = navArgs.id,
            mediaType = MediaType.safeValueOf(navArgs.mediaType),
            useNetwork = useNetwork,
            perPage = prefs.listSize,
            language = prefs.language,
            scoreFormat = prefs.scoreFormat
        )
    }.asResource().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(1000),
        initialValue = Resource.loading()
    )

    // TODO: Figure out how cache is updated here.
    fun updateMediaListEntry(params: EntryUpdateParams) = viewModelScope.launch(Dispatchers.IO) {
        userRepository.updateMediaListEntry(params = params).collect {
            Log.d("UpdatedMediaListEntry", "updateMediaListEntry: id: ${it.getOrNull()?.mediaId}")
        }
        refresh {}
    }

    fun toggleFavourite(type: Media.Small.Type, id: Int, isFavourite: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        userRepository.toggleFavourite(type = type, id = id).collect {
            Log.d("FavouritedMedia", "toggleFavourite: id: $id")
        }
        userRepository.toggleFavouriteInCache(id, isFavourite)
    }

    fun refresh(setIsRefreshing: (Boolean) -> Unit) = viewModelScope.launch(Dispatchers.IO) {
        setIsRefreshing(true)
        useNetwork = true
        refreshTrigger.emit(Unit)
        delay(1500.milliseconds)
        useNetwork = false
        setIsRefreshing(false)
    }

    fun requestDownloadImage(imageUrl: String): DownloadManager.Request =
        DownloadManager.Request(imageUrl.toUri())
            .setMimeType("image/jpeg")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setTitle("image.jpg")
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "image.jpg")

    fun shareText(
        linkUrl: String?,
        context: Context,
    ) {
        val sendIntent: Intent = Intent().apply {
            action = ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, linkUrl)
            type = "text/plain"
        }

        val shareIntent = Intent.createChooser(sendIntent, null)
        context.startActivity(shareIntent)
    }
}
