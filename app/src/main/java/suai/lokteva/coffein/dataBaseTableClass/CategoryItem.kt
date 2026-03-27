package suai.lokteva.coffein.dataBaseTableClass

import kotlinx.serialization.Serializable

@Serializable
class CategoryItem(
    var id: Int,
    var name_category: String,
    var image: String?,
)
