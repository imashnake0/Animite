package com.imashnake.animite.api.anilist.sanitize.settings

import com.imashnake.animite.api.anilist.sanitize.media.Media.Language
import com.imashnake.animite.api.anilist.type.ScoreFormat

data class Prefs(
    val isNsfwEnabled: Boolean = false,
    val language: Language = Language.DEFAULT,
    val listSize: Int = 10,
    // TODO: What should the default score format be?
    val scoreFormat: ScoreFormat = ScoreFormat.POINT_10_DECIMAL
)
