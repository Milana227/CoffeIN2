package suai.lokteva.coffein.dataBaseTableClass
import kotlinx.serialization.Serializable

@Serializable
class ProductInOrder(
    var id_order: Int,
    var id_product: Int,
    var amount: Int,
)
