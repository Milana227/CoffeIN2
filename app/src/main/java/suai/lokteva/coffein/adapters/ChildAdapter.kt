package suai.lokteva.coffein.adapters

//noinspection SuspiciousImport
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import io.github.jan.supabase.exceptions.UnknownRestException
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import suai.lokteva.coffein.R
import suai.lokteva.coffein.SupabaseClient
import suai.lokteva.coffein.UserSession
import suai.lokteva.coffein.bottomSheets.ProductDetailBottomSheet
import suai.lokteva.coffein.dataBaseTableClass.Basket
import suai.lokteva.coffein.dataBaseTableClass.Favorites
import suai.lokteva.coffein.dataBaseTableClass.Product

class ChildAdapter(private val productList: List<Product>, private val context: Context) :
    RecyclerView.Adapter<ChildAdapter.ChildViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ChildViewHolder {
        val view: View =
            LayoutInflater.from(parent.context).inflate(R.layout.item, parent, false)
        return ChildViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ChildViewHolder,
        position: Int,
    ) {
        if (!UserSession.isAnonymous) {
            holder.favoriteImage.visibility = View.VISIBLE
            holder.add.visibility = View.VISIBLE
        } else {
            holder.favoriteImage.visibility = View.GONE
            holder.add.visibility = View.GONE
        }
        val childItem = productList[position]
        Picasso.get()
            .load(childItem.image)
            .placeholder(R.drawable.cake)
            .error(R.drawable.cake)
            .into(holder.imageView)
        holder.textView.text = childItem.Name
        holder.price.text = "${childItem.Price} руб."
        if (childItem.favorite) {
            holder.favoriteImage.setImageResource(R.drawable.favorite_red)
        } else {
            holder.favoriteImage.setImageResource(R.drawable.favorite)
        }

        holder.add.setOnClickListener {
            CoroutineScope(Dispatchers.Main).launch {
                addToCart(childItem.id_product)
            }
        }

        holder.item.setOnClickListener {
            val bundle =
                Bundle().apply {
                    putInt("id_product", childItem.id_product)
                    putString("name", childItem.Name)
                    putString("description", childItem.Description)
                    putString("compound", childItem.Compound)
                    putDouble("proteins", childItem.Proteins)
                    putDouble("fats", childItem.Fats)
                    putDouble("carbohydrates", childItem.Carbohydrates)
                    putDouble("price", childItem.Price)
                    putDouble("energyValueProduct", childItem.Energy_value)
                    putInt("category", childItem.Category)
                    putString("image", childItem.image)
                    putBoolean("favorite", childItem.favorite)
                }

            val bottomSheet = ProductDetailBottomSheet()
            bottomSheet.arguments = bundle
            bottomSheet.show((holder.itemView.context as AppCompatActivity).supportFragmentManager, bottomSheet.tag)
        }

        holder.favoriteImage.setOnClickListener {
            val identities = SupabaseClient.auth.currentIdentitiesOrNull()
            val id = identities!![0].userId
            val favorite = Favorites(id_users = id, id_product = childItem.id_product)
            try {
                childItem.favorite = !childItem.favorite
                if (childItem.favorite) {
                    holder.favoriteImage.setImageResource(R.drawable.favorite_red)
                    CoroutineScope(Dispatchers.Main).launch {
                        addFavorites(favorite)
                    }
                } else {
                    holder.favoriteImage.setImageResource(R.drawable.favorite)
                    CoroutineScope(Dispatchers.Main).launch {
                        deleteFavorites(favorite)
                    }
                }
            } catch (e: UnknownRestException) {
                childItem.favorite = !childItem.favorite
            }
        }
    }

    suspend fun addFavorites(favorite: Favorites) {
        SupabaseClient.client.from("Favorites").insert(favorite)
    }

    suspend fun deleteFavorites(favorite: Favorites) {
        SupabaseClient.client.from("Favorites").delete {
            filter {
                eq("id_product", favorite.id_product!!)
                eq("id_users", favorite.id_users)
            }
        }
    }

    private suspend fun addToCart(idProduct: Int?) {
        try {
            val identities = SupabaseClient.auth.currentIdentitiesOrNull()
            val id = identities!![0].userId
            val product = Basket(id_user = id, id_product = idProduct!!)
            SupabaseClient.client.from("Basket").insert(product)
            Toast.makeText(context, "Товар добавлен в корзину", Toast.LENGTH_SHORT).show()
        } catch (e: UnknownRestException) {
            Toast.makeText(context, "Товар уже добавлен в корзину", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int {
        return productList.size
    }

    class ChildViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var imageView: ImageView = itemView.findViewById(R.id.imageView2)
        var textView: TextView = itemView.findViewById(R.id.name)
        var price: TextView = itemView.findViewById(R.id.price)
        var item: LinearLayout = itemView.findViewById(R.id.product_item)
        var favoriteImage = itemView.findViewById<ImageView>(R.id.imageFavorite)
        var add: CardView = itemView.findViewById(R.id.add)
    }
}
