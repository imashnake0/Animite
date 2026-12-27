package com.imashnake.animite.api.preferences.ext

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal fun <T> DataStore<Preferences>.getValue(
    key: Preferences.Key<T>,
    default: T? = null
) = data.map {
    it[key] ?: default
}.distinctUntilChanged()

internal suspend fun <T> DataStore<Preferences>.setValue(
    key: Preferences.Key<T>,
    value: T?
) = edit {
    if (value != null) it[key] = value
    else it.remove(key)
}
