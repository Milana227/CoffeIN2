package suai.lokteva.coffein.domain.main

import suai.lokteva.coffein.dataBaseTableClass.ParentItem
import suai.lokteva.coffein.dataBaseTableClass.Promotion

interface MainRepository {
    suspend fun loadPromotions(): List<Promotion>

    suspend fun loadCategories(userId: String): List<ParentItem>

    fun currentUserId(): String?
}
