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
class MenuViewModel
    @Inject
    constructor(
        private val menuRepository: MenuRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(MenuUiState())
        val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

        private val _effects = MutableSharedFlow<MenuUiEffect>()
        val effects: SharedFlow<MenuUiEffect> = _effects.asSharedFlow()

        fun loadCategories() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, isSearchMode = false, products = emptyList()) }
                runCatching {
                    menuRepository.loadCategories()
                }.onSuccess { categories ->
                    _uiState.update {
                        it.copy(categories = categories, isLoading = false, isSearchMode = false)
                    }
                }.onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    _effects.emit(
                        MenuUiEffect.ShowMessage(ErrorMessageMapper.mainLoadError(error)),
                    )
                }
            }
        }

        fun searchProducts(query: String) {
            if (query.isBlank()) {
                loadCategories()
                return
            }

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, isSearchMode = true) }
                runCatching {
                    menuRepository.searchProducts(query)
                }.onSuccess { products ->
                    _uiState.update {
                        it.copy(products = products, isLoading = false, isSearchMode = true)
                    }
                }.onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    _effects.emit(
                        MenuUiEffect.ShowMessage(ErrorMessageMapper.mainLoadError(error)),
                    )
                }
            }
        }
    }
