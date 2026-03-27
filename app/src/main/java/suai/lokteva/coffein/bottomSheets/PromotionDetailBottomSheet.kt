package suai.lokteva.coffein.bottomSheets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.squareup.picasso.Picasso
import suai.lokteva.coffein.R

class PromotionDetailBottomSheet : BottomSheetDialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val view = inflater.inflate(R.layout.promotion_detal, container, false)
        arguments?.let {
            val promotionName = it.getString("name")
            view.findViewById<TextView>(R.id.promotionName).text = promotionName
            val promotionImage = it.getString("image")
            Picasso.get()
                .load(promotionImage)
                .placeholder(R.drawable.new_year)
                .error(R.drawable.new_year)
                .into(view.findViewById<ImageView>(R.id.promotionImage))
            val promotionDescription = it.getString("description")
            view.findViewById<TextView>(R.id.promotionDescription).text = promotionDescription
        }
        return view
    }
}
