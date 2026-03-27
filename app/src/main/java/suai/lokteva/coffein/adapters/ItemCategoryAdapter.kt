package suai.lokteva.coffein.adapters

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.navigation.NavController
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import suai.lokteva.coffein.R
import suai.lokteva.coffein.dataBaseTableClass.CategoryItem

class ItemCategoryAdapter(
    private val dataset: List<CategoryItem>,
    private val navController: NavController,
) :
    RecyclerView.Adapter<ItemCategoryAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.image_menu_category)
        val name: TextView = view.findViewById(R.id.name_category)
        val item: FrameLayout = view.findViewById(R.id.category_item)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {
        val view =
            LayoutInflater.from(parent.context)
                .inflate(R.layout.menu_category_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = dataset.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) {
        Picasso.get()
            .load(dataset[position].image)
            .placeholder(R.drawable.new_year)
            .error(R.drawable.new_year)
            .into(holder.image)
        holder.name.text = dataset[position].name_category
        holder.item.setOnClickListener {
            val bundle =
                Bundle().apply {
                    putInt("categoryId", dataset[position].id)
                    putString("categoryName", dataset[position].name_category)
                    putString("categoryImage", dataset[position].image)
                }
            navController.navigate(R.id.categoryMenuFragment, bundle)
        }
    }
}
