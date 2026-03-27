package suai.lokteva.coffein.feature.basket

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
import suai.lokteva.coffein.dataBaseTableClass.Product
import suai.lokteva.coffein.domain.basket.BasketRepository
import javax.inject.Inject

@HiltViewModel
class BasketViewModel
    @Inject
    constructor(
        private val basketRepository: BasketRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(BasketUiState())
        val uiState: StateFlow<BasketUiState> = _uiState.asStateFlow()

        private val _effects = MutableSharedFlow<BasketUiEffect>()
        val effects: SharedFlow<BasketUiEffect> = _effects.asSharedFlow()

        fun loadBasket() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                runCatching {
                    basketRepository.loadBasketProducts()
                }.onSuccess { items ->
                    _uiState.update {
                        it.copy(
                            items = items.map(::cloneProduct),
                            totalPrice = calculateTotal(items),
                            isLoading = false,
                        )
                    }
                }.onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    _effects.emit(BasketUiEffect.ShowMessage(ErrorMessageMapper.mainLoadError(error)))
                }
            }
        }

        fun onIncreaseAmount(productId: Int) {
            updateProductAmount(productId, +1)
        }

        fun onDecreaseAmount(productId: Int) {
            updateProductAmount(productId, -1)
        }

        fun onDeleteItem(productId: Int) {
            viewModelScope.launch {
                runCatching {
                    basketRepository.removeBasketItem(productId)
                }.onSuccess {
                    _uiState.update { state ->
                        val updatedItems = state.items.filterNot { it.id_product == productId }
                        state.copy(items = updatedItems, totalPrice = calculateTotal(updatedItems))
                    }
                }.onFailure { error ->
                    _effects.emit(BasketUiEffect.ShowMessage(ErrorMessageMapper.mainLoadError(error)))
                }
            }
        }

        fun placeOrder() {
            val items = _uiState.value.items
            if (items.isEmpty()) {
                viewModelScope.launch {
                    _effects.emit(BasketUiEffect.ShowMessage("Невозможно оформить заказ. Корзина пуста"))
                }
                return
            }

            viewModelScope.launch {
                _effects.emit(BasketUiEffect.OpenCheckout(items.map(::cloneProduct)))
                _uiState.update { it.copy(isSubmittingOrder = true) }

                runCatching {
                    basketRepository.createOrder(items)
                    basketRepository.clearBasket(items.map { it.id_product })
                }.onSuccess {
                    _uiState.update {
                        it.copy(items = emptyList(), totalPrice = 0.0, isSubmittingOrder = false)
                    }
                    _effects.emit(BasketUiEffect.OrderCompleted)
                }.onFailure { error ->
                    _uiState.update { it.copy(isSubmittingOrder = false) }
                    _effects.emit(BasketUiEffect.ShowMessage(ErrorMessageMapper.mainLoadError(error)))
                }
            }
        }

        private fun updateProductAmount(
            productId: Int,
            delta: Int,
        ) {
            _uiState.update { state ->
                val updatedItems =
                    state.items.map { product ->
                        if (product.id_product == productId) {
                            val updated = cloneProduct(product)
                            val nextAmount = (updated.amount + delta).coerceIn(1, 20)
                            updated.amount = nextAmount
                            updated
                        } else {
                            cloneProduct(product)
                        }
                    }
                state.copy(items = updatedItems, totalPrice = calculateTotal(updatedItems))
            }
        }

        private fun calculateTotal(items: List<Product>): Double {
            return items.sumOf { it.Price * it.amount }
        }

        private fun cloneProduct(product: Product): Product {
            return Product(
                id_product = product.id_product,
                Name = product.Name,
                Description = product.Description,
                Compound = product.Compound,
                Proteins = product.Proteins,
                Fats = product.Fats,
                Carbohydrates = product.Carbohydrates,
                Energy_value = product.Energy_value,
                Price = product.Price,
                Category = product.Category,
                image = product.image,
                favorite = product.favorite,
                amount = product.amount,
            )
        }
    }
