package suai.lokteva.coffein.domain.menu

import suai.lokteva.coffein.dataBaseTableClass.CategoryItem
import suai.lokteva.coffein.dataBaseTableClass.Product

interface MenuRepository {
    suspend fun loadCategories(): List<CategoryItem>

    suspend fun searchProducts(query: String): List<Product>

    suspend fun loadProductsByCategory(categoryId: String): List<Product>

    suspend fun loadFavoriteProducts(): List<Product>

    fun currentUserId(): String?
}
