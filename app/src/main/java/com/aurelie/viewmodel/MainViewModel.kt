package com.aurelie.viewmodel

import androidx.lifecycle.*
import com.aurelie.data.local.MoodEntity
import com.aurelie.data.remote.QuoteModel
import com.aurelie.data.repository.MoodRepository
import kotlinx.coroutines.launch

class MainViewModel(private val repository: MoodRepository) : ViewModel() {

    val allMoods: LiveData<List<MoodEntity>> = repository.allMoods.asLiveData()
    val dailyQuote = MutableLiveData<QuoteModel>()

    fun getQuote() {
        viewModelScope.launch {
            try {
                dailyQuote.value = repository.fetchDailyQuote()
            } catch (e: Exception) {
            }
        }
    }

    fun addMood(mood: MoodEntity) {
        viewModelScope.launch {
            repository.insert(mood)
        }
    }

    fun deleteMood(mood: MoodEntity) = viewModelScope.launch {
        repository.delete(mood)
    }

    fun clearAllMoods() = viewModelScope.launch {
        repository.clearAll()
    }

}
class MainViewModelFactory(private val repository: MoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(repository) as T
    }
}