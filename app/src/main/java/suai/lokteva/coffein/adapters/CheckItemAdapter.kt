package suai.lokteva.coffein.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import suai.lokteva.coffein.R
import suai.lokteva.coffein.dataBaseTableClass.Product

class CheckItemAdapter(
    private val dataset: List<Product>,
    private val onChange: (Double) -> Unit,
) :
    RecyclerView.Adapter<CheckItemAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.check_item_name)
        val amount: TextView = view.findViewById(R.id.check_item_amount)
        val price: TextView = view.findViewById(R.id.check_item_price)
        val result: TextView = view.findViewById(R.id.resultSum)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {
        val view =
            LayoutInflater.from(parent.context)
                .inflate(R.layout.check_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = dataset.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) {
        holder.name.text = dataset[position].Name
        holder.price.text = dataset[position].Price.toString()
        holder.amount.text = dataset[position].amount.toString()
        holder.result.text = (dataset[position].amount * dataset[position].Price).toString()
        onChange(dataset.sumOf { it.Price * it.amount })
    }
}
