package com.example.silvercareapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.silvercareapp.data.model.CognitiveRecord
import com.example.silvercareapp.data.model.CognitiveRecordRequest
import com.example.silvercareapp.data.model.CognitiveSummary
import com.example.silvercareapp.data.repository.CognitiveRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CognitiveViewModel : ViewModel() {

    private val repository = CognitiveRepository()

    private val _summary = MutableStateFlow(CognitiveSummary())
    val summary: StateFlow<CognitiveSummary> = _summary

    private val _records = MutableStateFlow<List<CognitiveRecord>>(emptyList())
    val records: StateFlow<List<CognitiveRecord>> = _records

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    /** 本局成绩是否同步失败（离线时游戏照常可玩，仅提示未同步） */
    private val _syncFailed = MutableStateFlow(false)
    val syncFailed: StateFlow<Boolean> = _syncFailed

    fun load(elderId: Long?) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.getSummary(elderId)
                .onSuccess { _summary.value = it }
                .onFailure { _errorMessage.value = it.message }
            repository.getRecords(elderId)
                .onSuccess { _records.value = it }
                .onFailure { if (_errorMessage.value == null) _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    /** 一局结束后上报成绩；成功后刷新汇总，失败只标记未同步（不打断游戏体验） */
    fun submitResult(
        elderId: Long?,
        gameType: String,
        score: Int,
        maxScore: Int,
        durationSeconds: Int,
    ) {
        viewModelScope.launch {
            _syncFailed.value = false
            repository.record(
                CognitiveRecordRequest(
                    elderUserId = elderId,
                    gameType = gameType,
                    score = score,
                    maxScore = maxScore,
                    durationSeconds = durationSeconds,
                )
            )
                .onSuccess {
                    repository.getSummary(elderId).onSuccess { s -> _summary.value = s }
                    repository.getRecords(elderId).onSuccess { r -> _records.value = r }
                }
                .onFailure { _syncFailed.value = true }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
