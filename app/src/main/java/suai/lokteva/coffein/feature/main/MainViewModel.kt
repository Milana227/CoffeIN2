package suai.lokteva.coffein.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import suai.lokteva.coffein.core.presentation.ErrorMessageMapper
import suai.lokteva.coffein.domain.main.MainRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        private val mainRepository: MainRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(MainUiState())
        val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

        private val _effects = MutableSharedFlow<MainUiEffect>()
        val effects: SharedFlow<MainUiEffect> = _effects.asSharedFlow()

        private var initialized = false

        fun loadInitialData() {
            if (initialized) return
            initialized = true

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                runCatching {
                    val promotions = mainRepository.loadPromotions()
                    val userId = mainRepository.currentUserId()
                    val categories =
                        if (userId != null) {
                            mainRepository.loadCategories(userId)
                        } else {
                            emptyList()
                        }
                    promotions to categories
                }.onSuccess { (promotions, categories) ->
                    _uiState.update {
                        it.copy(
                            promotions = promotions,
                            selectedPromotionIndex = 0,
                            categories = categories,
                            isLoading = false,
                        )
                    }
                }.onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    _effects.emit(MainUiEffect.ShowMessage(ErrorMessageMapper.mainLoadError(error)))
                }
            }
        }

        fun onPromotionSwitchRequested() {
            _uiState.update { state ->
                if (state.promotions.isEmpty()) {
                    state
                } else {
                    val nextIndex = (state.selectedPromotionIndex + 1) % state.promotions.size
                    state.copy(selectedPromotionIndex = nextIndex)
                }
            }
        }
    }
