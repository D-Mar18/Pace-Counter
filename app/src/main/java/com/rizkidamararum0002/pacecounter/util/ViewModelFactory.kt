package com.rizkidamararum0002.pacecounter.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rizkidamararum0002.pacecounter.database.PaceDao
import com.rizkidamararum0002.pacecounter.viewmodel.MainViewModel
import kotlin.jvm.java

class ViewModelFactory(
    private val dao: PaceDao,
    private val preferences: SettingsPreferences
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(dao, preferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}