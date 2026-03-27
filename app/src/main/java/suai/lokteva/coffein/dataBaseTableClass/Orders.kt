package suai.lokteva.coffein.dataBaseTableClass
import kotlinx.serialization.Serializable

@Serializable
class Orders(
    var id_order: Int?,
    var id_user: String,
)
