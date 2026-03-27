package suai.lokteva.coffein.feature.menu

import suai.lokteva.coffein.dataBaseTableClass.CategoryItem
import suai.lokteva.coffein.dataBaseTableClass.Product

data class MenuUiState(
    val categories: List<CategoryItem> = emptyList(),
    val products: List<Product> = emptyList(),
    val isSearchMode: Boolean = false,
    val isLoading: Boolean = false,
)

sealed interface MenuUiEffect {
    data class ShowMessage(val message: String) : MenuUiEffect
}

data class CategoryMenuUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
)

sealed interface CategoryMenuUiEffect {
    data class ShowMessage(val message: String) : CategoryMenuUiEffect
}

data class FavoriteUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
)

sealed interface FavoriteUiEffect {
    data class ShowMessage(val message: String) : FavoriteUiEffect
}
