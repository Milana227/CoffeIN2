package suai.lokteva.coffein.domain.basket

import suai.lokteva.coffein.dataBaseTableClass.Product

interface BasketRepository {
    suspend fun loadBasketProducts(): List<Product>

    suspend fun removeBasketItem(productId: Int)

    suspend fun createOrder(items: List<Product>)

    suspend fun clearBasket(productIds: List<Int>)

    fun currentUserId(): String?
}
