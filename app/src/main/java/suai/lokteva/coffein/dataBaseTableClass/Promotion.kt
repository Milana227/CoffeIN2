package suai.lokteva.coffein.dataBaseTableClass
import kotlinx.serialization.Serializable

@Serializable
class Promotion(
    val id: Int,
    val Name: String,
    val Short_description: String,
    val Description: String,
    val image: String,
)
