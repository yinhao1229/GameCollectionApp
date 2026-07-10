package com.gamecollection.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gamecollection.data.repository.GameRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: GameRepository
) : ViewModel() {

    val user = repository.getUser().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    val achievements = repository.getAllAchievements().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val nickname: StateFlow<String> = user.map { it?.nickname ?: "小朋友" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "小朋友")

    val stars: StateFlow<Int> = user.map { it?.stars ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            repository.getOrCreateUser()
        }
    }

    fun addStars(amount: Int) {
        viewModelScope.launch {
            val current = user.value?.stars ?: 0
            repository.updateStars(current + amount)
        }
    }

    class Factory(private val repository: GameRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}