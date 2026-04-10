package com.aappultra56projihhmyroh.toneshifter.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.aappultra56projihhmyroh.toneshifter.data.ToneRepository
import com.aappultra56projihhmyroh.toneshifter.data.local.ToneDatabase
import com.aappultra56projihhmyroh.toneshifter.data.local.ToneShiftEntity
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ToneRepository
    val allHistory: LiveData<List<ToneShiftEntity>>
    val savedShifts: LiveData<List<ToneShiftEntity>>

    init {
        val toneShiftDao = ToneDatabase.getDatabase(application).toneShiftDao()
        repository = ToneRepository(toneShiftDao)
        allHistory = repository.allHistory.asLiveData()
        savedShifts = repository.savedShifts.asLiveData()
    }

    // Dashboard State
    val inputText = MutableLiveData<String>("")
    val selectedTones = MutableLiveData<List<String>>(emptyList())
    
    private val _rewriteResult = MutableLiveData<String?>(null)
    val rewriteResult: LiveData<String?> = _rewriteResult

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun rewriteText() {
        val text = inputText.value ?: ""
        val tones = selectedTones.value ?: emptyList()
        
        if (text.isBlank() || tones.isEmpty()) {
            _error.value = "Please enter text and select at least one tone."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = repository.rewriteText(text, tones)
            if (result != null) {
                _rewriteResult.value = result
                // Auto-save to history
                repository.insert(ToneShiftEntity(
                    originalText = text,
                    rewrittenText = result,
                    selectedTones = tones.joinToString(", ")
                ))
            } else {
                _error.value = "Failed to rewrite text. Please try again."
            }
            _isLoading.value = false
        }
    }

    fun saveShift(toneShift: ToneShiftEntity) {
        viewModelScope.launch {
            repository.update(toneShift.copy(isSaved = true))
        }
    }
    
    fun unsaveShift(toneShift: ToneShiftEntity) {
        viewModelScope.launch {
            repository.update(toneShift.copy(isSaved = false))
        }
    }

    fun deleteShift(toneShift: ToneShiftEntity) {
        viewModelScope.launch {
            repository.delete(toneShift)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllData()
        }
    }
}