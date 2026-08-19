package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.PotentialMatch
import com.example.data.repository.MatchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MatchViewModel(
    private val repository: MatchRepository = MatchRepository()
) : ViewModel() {

    val matches: StateFlow<List<PotentialMatch>> = repository.matches

    private val _selectedMatch = MutableStateFlow<PotentialMatch?>(null)
    val selectedMatch: StateFlow<PotentialMatch?> = _selectedMatch.asStateFlow()

    fun selectMatch(matchId: String) {
        _selectedMatch.value = repository.getMatchById(matchId)
    }

    fun verifyMatch(matchId: String, verified: Boolean) {
        viewModelScope.launch {
            repository.verifyMatch(matchId, verified)
            if (_selectedMatch.value?.id == matchId) {
                _selectedMatch.value = _selectedMatch.value?.copy(status = if (verified) "VERIFIED" else "DISMISSED")
            }
        }
    }

    fun reloadDemoMatches() {
        repository.resetToDemoData()
    }
}
