package suai.lokteva.coffein.feature.menu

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
import suai.lokteva.coffein.domain.menu.MenuRepository
import javax.inject.Inject

@HiltViewModel
class FavoriteViewModel
    @Inject
    constructor(
        private val menuRepository: MenuRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(FavoriteUiState())
        val uiState: StateFlow<FavoriteUiState> = _uiState.asStateFlow()

        private val _effects = MutableSharedFlow<FavoriteUiEffect>()
        val effects: SharedFlow<FavoriteUiEffect> = _effects.asSharedFlow()

        fun loadFavorites() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                runCatching {
                    menuRepository.loadFavoriteProducts()
                }.onSuccess { products ->
                    _uiState.update { it.copy(products = products, isLoading = false) }
                }.onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    _effects.emit(
                        FavoriteUiEffect.ShowMessage(ErrorMessageMapper.mainLoadError(error)),
                    )
                }
            }
        }
    }
