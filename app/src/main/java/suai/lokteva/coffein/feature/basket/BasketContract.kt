package suai.lokteva.coffein.feature.basket

import suai.lokteva.coffein.dataBaseTableClass.Product

data class BasketUiState(
    val items: List<Product> = emptyList(),
    val totalPrice: Double = 0.0,
    val isLoading: Boolean = false,
    val isSubmittingOrder: Boolean = false,
)

sealed interface BasketUiEffect {
    data class ShowMessage(val message: String) : BasketUiEffect

    data class OpenCheckout(val items: List<Product>) : BasketUiEffect

    data object OrderCompleted : BasketUiEffect
}
