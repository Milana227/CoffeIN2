package suai.lokteva.coffein.dataBaseTableClass
import kotlinx.serialization.Serializable

@Serializable
class ParentItem(var id: Int, var name_category: String, private var productList: List<Product> = listOf()) {
    fun getChildItemList(): List<Product> {
        return productList
    }

    fun setChildItemList(productList: List<Product>) {
        this.productList = productList
    }
}
