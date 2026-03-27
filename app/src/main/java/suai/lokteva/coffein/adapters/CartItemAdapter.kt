package suai.lokteva.coffein.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import suai.lokteva.coffein.R
import suai.lokteva.coffein.dataBaseTableClass.Product

class CartItemAdapter(
    private val dataset: List<Product>,
    private val onIncrease: (Int) -> Unit,
    private val onDecrease: (Int) -> Unit,
    private val onDelete: (Int) -> Unit,
) :
    RecyclerView.Adapter<CartItemAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imageView4)
        val name: TextView = view.findViewById(R.id.name_item_cart)
        val amount: TextView = view.findViewById(R.id.amount)
        val price: TextView = view.findViewById(R.id.price_item_cart)
        val addAmount: TextView = view.findViewById(R.id.addAmount)
        val reduceAmount: TextView = view.findViewById(R.id.reduceAmount)
        val delete: ImageView = view.findViewById(R.id.delete)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {
        val view =
            LayoutInflater.from(parent.context)
                .inflate(R.layout.cart_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = dataset.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) {
        val item = dataset[position]
        Picasso.get()
            .load(item.image)
            .placeholder(R.drawable.cake)
            .error(R.drawable.cake)
            .into(holder.image)
        holder.name.text = item.Name
        holder.price.text = (item.Price * item.amount).toString()
        holder.amount.text = item.amount.toString()
        holder.addAmount.setOnClickListener {
            if (item.amount < 20) {
                onIncrease(item.id_product)
            }
        }
        holder.reduceAmount.setOnClickListener {
            if (item.amount > 1) {
                onDecrease(item.id_product)
            }
        }
        holder.delete.setOnClickListener {
            onDelete(item.id_product)
        }
    }
}
