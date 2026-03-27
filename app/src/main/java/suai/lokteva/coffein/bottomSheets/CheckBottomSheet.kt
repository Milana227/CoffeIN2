package suai.lokteva.coffein.bottomSheets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import suai.lokteva.coffein.R
import suai.lokteva.coffein.adapters.CheckItemAdapter
import suai.lokteva.coffein.dataBaseTableClass.Product
import java.util.Calendar

class CheckBottomSheet : BottomSheetDialogFragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CheckItemAdapter
    private var items: List<Product> = listOf()
    private lateinit var orderSum: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val view = inflater.inflate(R.layout.check, container, false)
        recyclerView = view.findViewById(R.id.check_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(context)
        orderSum = view.findViewById(R.id.orderSum)
        adapter = CheckItemAdapter(items) { sum -> orderSum.text = sum.toString() }
        recyclerView.adapter = adapter
        val dateTextView: TextView = view.findViewById(R.id.odredDate)
        val now: Calendar = Calendar.getInstance()
        dateTextView.text = "${now.get(Calendar.DATE)}.${now.get(Calendar.MONTH)}.${now.get(Calendar.YEAR)}"

        if (items.isNotEmpty()) {
            updateAdapter()
        }

        return view
    }

    fun setItems(newItems: List<Product>) {
        items = newItems
        if (::adapter.isInitialized) {
            updateAdapter()
        }
    }

    private fun updateAdapter() {
        // Обновление адаптера с новыми элементами
        adapter = CheckItemAdapter(items) { sum -> orderSum.text = sum.toString() }
        recyclerView.adapter = adapter
    }
}
