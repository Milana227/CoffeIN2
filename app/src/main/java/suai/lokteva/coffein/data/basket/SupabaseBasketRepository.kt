package suai.lokteva.coffein.data.basket

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import suai.lokteva.coffein.dataBaseTableClass.Basket
import suai.lokteva.coffein.dataBaseTableClass.Orders
import suai.lokteva.coffein.dataBaseTableClass.Product
import suai.lokteva.coffein.dataBaseTableClass.ProductInOrder
import suai.lokteva.coffein.domain.basket.BasketRepository

class SupabaseBasketRepository(
    private val postgrest: Postgrest,
    private val auth: Auth,
) : BasketRepository {
    override suspend fun loadBasketProducts(): List<Product> {
        val userId = requireUserId()
        val productsForBasket =
            postgrest.from("Basket")
                .select(columns = Columns.list("id_product", "id_user")) {
                    filter { eq("id_user", userId) }
                }
                .decodeList<Basket>()

        val productIds = productsForBasket.map { it.id_product.toString() }
        if (productIds.isEmpty()) return emptyList()

        return postgrest.from("Products")
            .select {
                filter {
                    isIn("id_product", productIds)
                }
            }
            .decodeList()
    }

    override suspend fun removeBasketItem(productId: Int) {
        val userId = requireUserId()
        postgrest.from("Basket").delete {
            filter {
                eq("id_product", productId)
                eq("id_user", userId)
            }
        }
    }

    override suspend fun createOrder(items: List<Product>) {
        val userId = requireUserId()
        val orderPayload = mapOf("id_user" to userId)
        val order =
            postgrest.from("Orders")
                .insert(orderPayload) {
                    select()
                }
                .decodeSingle<Orders>()

        val orderId = order.id_order ?: error("Order id is null")
        val productsInOrder =
            items.map { product ->
                ProductInOrder(
                    id_order = orderId,
                    id_product = product.id_product,
                    amount = product.amount,
                )
            }

        postgrest.from("ProductInOrder").insert(productsInOrder)
    }

    override suspend fun clearBasket(productIds: List<Int>) {
        if (productIds.isEmpty()) return
        val userId = requireUserId()
        postgrest.from("Basket").delete {
            filter {
                isIn("id_product", productIds)
                eq("id_user", userId)
            }
        }
    }

    override fun currentUserId(): String? {
        return auth.currentIdentitiesOrNull()?.firstOrNull()?.userId
    }

    private fun requireUserId(): String {
        return currentUserId() ?: error("User is not authenticated")
    }
}
