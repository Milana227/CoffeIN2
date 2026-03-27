package suai.lokteva.coffein.data.main

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import suai.lokteva.coffein.dataBaseTableClass.Favorites
import suai.lokteva.coffein.dataBaseTableClass.ParentItem
import suai.lokteva.coffein.dataBaseTableClass.Product
import suai.lokteva.coffein.dataBaseTableClass.Promotion
import suai.lokteva.coffein.domain.main.MainRepository

class SupabaseMainRepository(
    private val postgrest: Postgrest,
    private val auth: Auth,
) : MainRepository {
    override suspend fun loadPromotions(): List<Promotion> {
        return postgrest.from("Promotion")
            .select()
            .decodeList()
    }

    override suspend fun loadCategories(userId: String): List<ParentItem> {
        val categories =
            postgrest.from("Categories")
                .select(columns = Columns.list("id", "name_category"))
                .decodeList<ParentItem>()

        val favoriteProducts =
            postgrest.from("Favorites")
                .select(columns = Columns.list("id_product", "id_users")) {
                    filter { eq("id_users", userId) }
                }
                .decodeList<Favorites>()

        val favoriteProductIds = favoriteProducts.mapNotNull { it.id_product }.toSet()

        categories.forEach { category ->
            val products =
                postgrest.from("Products")
                    .select {
                        filter { eq("Category", category.id) }
                    }
                    .decodeList<Product>()

            products.forEach { product ->
                product.favorite = favoriteProductIds.contains(product.id_product)
            }

            category.setChildItemList(products)
        }

        return categories
    }

    override fun currentUserId(): String? {
        val userInfo = auth.currentUserOrNull()?.toString().orEmpty()
        return userInfo
            .split(", ")
            .firstOrNull { it.startsWith("id=") }
            ?.substringAfter("id=")
    }
}
