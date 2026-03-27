package suai.lokteva.coffein.data.menu

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import suai.lokteva.coffein.dataBaseTableClass.CategoryItem
import suai.lokteva.coffein.dataBaseTableClass.Favorites
import suai.lokteva.coffein.dataBaseTableClass.Product
import suai.lokteva.coffein.domain.menu.MenuRepository

class SupabaseMenuRepository(
    private val postgrest: Postgrest,
    private val auth: Auth,
) : MenuRepository {
    override suspend fun loadCategories(): List<CategoryItem> {
        return postgrest.from("Categories")
            .select(columns = Columns.list("id", "name_category", "image"))
            .decodeList()
    }

    override suspend fun searchProducts(query: String): List<Product> {
        val products =
            postgrest.from("Products")
                .select {
                    filter {
                        ilike("Name", "%$query%")
                    }
                }
                .decodeList<Product>()

        return applyFavoriteFlags(products)
    }

    override suspend fun loadProductsByCategory(categoryId: String): List<Product> {
        val products =
            postgrest.from("Products")
                .select {
                    filter {
                        eq("Category", categoryId)
                    }
                }
                .decodeList<Product>()

        return applyFavoriteFlags(products)
    }

    override suspend fun loadFavoriteProducts(): List<Product> {
        val userId = currentUserId() ?: return emptyList()
        val favoriteProducts = loadUserFavorites(userId)
        val productIds = favoriteProducts.mapNotNull { it.id_product?.toString() }

        if (productIds.isEmpty()) {
            return emptyList()
        }

        val products =
            postgrest.from("Products")
                .select {
                    filter {
                        isIn("id_product", productIds)
                    }
                }
                .decodeList<Product>()

        val favoriteIds = favoriteProducts.mapNotNull { it.id_product }.toSet()
        products.forEach { product ->
            product.favorite = favoriteIds.contains(product.id_product)
        }
        return products
    }

    override fun currentUserId(): String? {
        val userInfo = auth.currentUserOrNull()?.toString().orEmpty()
        return userInfo
            .split(", ")
            .firstOrNull { it.startsWith("id=") }
            ?.substringAfter("id=")
    }

    private suspend fun applyFavoriteFlags(products: List<Product>): List<Product> {
        val userId = currentUserId() ?: return products
        val favoriteIds = loadUserFavorites(userId).mapNotNull { it.id_product }.toSet()
        products.forEach { product ->
            product.favorite = favoriteIds.contains(product.id_product)
        }
        return products
    }

    private suspend fun loadUserFavorites(userId: String): List<Favorites> {
        return postgrest.from("Favorites")
            .select(columns = Columns.list("id_product", "id_users")) {
                filter { eq("id_users", userId) }
            }
            .decodeList()
    }
}
