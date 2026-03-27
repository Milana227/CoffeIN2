package suai.lokteva.coffein.dataBaseTableClass

import kotlinx.serialization.Serializable

@Serializable
class Product(
    var id_product: Int,
    var Name: String,
    var Description: String = "описание",
    var Compound: String = "состав",
    var Proteins: Double = 1.2,
    var Fats: Double = 2.2,
    var Carbohydrates: Double = 3.2,
    var Energy_value: Double = 100.0,
    var Price: Double,
    var Category: Int,
    var image: String,
    var favorite: Boolean = false,
    var amount: Int = 1,
)
