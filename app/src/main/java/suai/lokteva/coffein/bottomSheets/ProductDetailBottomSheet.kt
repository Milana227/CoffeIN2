package suai.lokteva.coffein.bottomSheets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.squareup.picasso.Picasso
import io.github.jan.supabase.exceptions.UnknownRestException
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import suai.lokteva.coffein.R
import suai.lokteva.coffein.SupabaseClient
import suai.lokteva.coffein.UserSession
import suai.lokteva.coffein.dataBaseTableClass.Basket
import suai.lokteva.coffein.dataBaseTableClass.Favorites

class ProductDetailBottomSheet : BottomSheetDialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val view = inflater.inflate(R.layout.fragment_product_detail, container, false)
        val favoriteImage = view.findViewById<ImageView>(R.id.favoriteImageDatail)
        var favorite = false
        var idProduct: Int? = null
        arguments?.let {
            idProduct = it.getInt("id_product")
            val productName = it.getString("name")
            view.findViewById<TextView>(R.id.productName).text = productName
            val productDescription = it.getString("description")
            view.findViewById<TextView>(R.id.productDescription).text = productDescription
            val productCompound = it.getString("compound")
            view.findViewById<TextView>(R.id.compoundProduct).text = productCompound
            val productProteins = it.getDouble("proteins")
            view.findViewById<TextView>(R.id.proteinsProduct).text = "Белки: $productProteins"
            val productFats = it.getDouble("fats")
            view.findViewById<TextView>(R.id.fatsProduct).text = "Жиры: $productFats"
            val productCarbohydrates = it.getDouble("carbohydrates")
            view.findViewById<TextView>(R.id.carbohydratesProduct).text =
                "Углеводы: $productCarbohydrates"
            val productEnergyValueProduct = it.getDouble("carbohydrates")
            view.findViewById<TextView>(R.id.energyValueProduct).text =
                "Энерг.ценность: $productEnergyValueProduct"
            val productPrice = it.getDouble("price", 0.0)
            view.findViewById<TextView>(R.id.productPrice).text = "$productPrice руб."
            val productImage = it.getString("image")
            Picasso.get()
                .load(productImage)
                .placeholder(R.drawable.cake)
                .error(R.drawable.cake)
                .into(view.findViewById<ImageView>(R.id.product_image))
            favorite = it.getBoolean("favorite")
            if (favorite) {
                favoriteImage.setImageResource(R.drawable.favorite_red)
            } else {
                favoriteImage.setImageResource(R.drawable.favorite)
            }
        }
        if (!UserSession.isAnonymous) {
            view.findViewById<CardView>(R.id.add_and_favorite).visibility = View.VISIBLE
        } else {
            view.findViewById<CardView>(R.id.add_and_favorite).visibility = View.GONE
        }
        favoriteImage.setOnClickListener {
            val userInfo = SupabaseClient.auth.currentUserOrNull().toString()
            val parts = userInfo.split(", ")
            var id: String? = null
            for (part in parts) {
                when {
                    part.startsWith("id=") -> id = part.substringAfter("id=")
                }
            }
            val favoriteItem = Favorites(id_users = id!!, id_product = idProduct)
            try {
                favorite = !favorite
                if (favorite) {
                    favoriteImage.setImageResource(R.drawable.favorite_red)
                    CoroutineScope(Dispatchers.Main).launch {
                        addFavorites(favoriteItem)
                    }
                } else {
                    favoriteImage.setImageResource(R.drawable.favorite)
                    CoroutineScope(Dispatchers.Main).launch {
                        deleteFavorites(favoriteItem)
                    }
                }
            } catch (e: UnknownRestException) {
                favorite = !favorite
            }
        }
        val addButton: LinearLayout = view.findViewById(R.id.add_cart_button)
        addButton.setOnClickListener {
            CoroutineScope(Dispatchers.Main).launch {
                addToCart(idProduct)
            }
        }
        return view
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
}
