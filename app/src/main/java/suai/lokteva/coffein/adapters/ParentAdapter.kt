package suai.lokteva.coffein.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.RecycledViewPool
import suai.lokteva.coffein.R
import suai.lokteva.coffein.dataBaseTableClass.ParentItem

class ParentAdapter(parentItemList: List<ParentItem>, private val context: Context) :
    RecyclerView.Adapter<ParentAdapter.ParentViewHolder>() {
    private val parentItemList: List<ParentItem> = parentItemList
    private val viewPool = RecycledViewPool()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ParentViewHolder {
        val view: View =
            LayoutInflater.from(parent.context).inflate(R.layout.main_recycler_view, parent, false)
        return ParentViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ParentViewHolder,
        position: Int,
    ) {
        val parentItem: ParentItem = parentItemList[position]
        holder.textView.setText(parentItem.name_category)

        val layoutManager =
            LinearLayoutManager(
                holder.childRecyclerView.context,
                LinearLayoutManager.HORIZONTAL,
                false,
            )
        layoutManager.initialPrefetchItemCount = parentItem.getChildItemList()!!.size

        val childItemAdapter = ChildAdapter(parentItem.getChildItemList()!!, context)
        holder.childRecyclerView.layoutManager = layoutManager
        holder.childRecyclerView.adapter = childItemAdapter
        holder.childRecyclerView.setRecycledViewPool(viewPool)
    }

    override fun getItemCount(): Int {
        return parentItemList.size
    }

    class ParentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var textView: TextView = itemView.findViewById(R.id.parent_item_title)
        var childRecyclerView: RecyclerView =
            itemView.findViewById(R.id.child_recycler_view)
    }
}
