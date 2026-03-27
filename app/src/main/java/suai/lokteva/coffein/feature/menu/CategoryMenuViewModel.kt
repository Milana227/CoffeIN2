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
class CategoryMenuViewModel
    @Inject
    constructor(
        private val menuRepository: MenuRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(CategoryMenuUiState())
        val uiState: StateFlow<CategoryMenuUiState> = _uiState.asStateFlow()

        private val _effects = MutableSharedFlow<CategoryMenuUiEffect>()
        val effects: SharedFlow<CategoryMenuUiEffect> = _effects.asSharedFlow()

        fun loadProducts(categoryId: String) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                runCatching {
                    menuRepository.loadProductsByCategory(categoryId)
                }.onSuccess { products ->
                    _uiState.update { it.copy(products = products, isLoading = false) }
                }.onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    _effects.emit(
                        CategoryMenuUiEffect.ShowMessage(ErrorMessageMapper.mainLoadError(error)),
                    )
                }
            }
        }
    }
