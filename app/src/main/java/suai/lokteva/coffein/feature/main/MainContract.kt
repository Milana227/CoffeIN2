package suai.lokteva.coffein.feature.main

import suai.lokteva.coffein.dataBaseTableClass.ParentItem
import suai.lokteva.coffein.dataBaseTableClass.Promotion

data class MainUiState(
    val promotions: List<Promotion> = emptyList(),
    val selectedPromotionIndex: Int = 0,
    val categories: List<ParentItem> = emptyList(),
    val isLoading: Boolean = false,
)

sealed interface MainUiEffect {
    data class ShowMessage(val message: String) : MainUiEffect
}
