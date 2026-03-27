package suai.lokteva.coffein.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageSwitcher
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.ViewSwitcher
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import suai.lokteva.coffein.OnVisibilityChangeListener
import suai.lokteva.coffein.R
import suai.lokteva.coffein.adapters.ParentAdapter
import suai.lokteva.coffein.bottomSheets.PromotionDetailBottomSheet
import suai.lokteva.coffein.feature.main.MainUiEffect
import suai.lokteva.coffein.feature.main.MainUiState
import suai.lokteva.coffein.feature.main.MainViewModel

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [mainFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
@AndroidEntryPoint
class mainFragment : Fragment(), ViewSwitcher.ViewFactory {
    private var param1: String? = null
    private var param2: String? = null
    private var mImageSwitcher: ImageSwitcher? = null
    private lateinit var titleView: TextView
    private lateinit var descriptionView: TextView
    private lateinit var parentRecyclerView: RecyclerView
    private var indicatorLayout: LinearLayout? = null
    private val activeIndicatorColor = R.color.coffee_light
    private val inactiveIndicatorColor = R.color.white
    private var visibilityChangeListener: OnVisibilityChangeListener? = null
    private var lastPromotionCount: Int = -1

    private val viewModel: MainViewModel by viewModels()

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnVisibilityChangeListener) {
            visibilityChangeListener = context
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val view = inflater.inflate(R.layout.fragment_main, container, false)
        mImageSwitcher = view.findViewById(R.id.imageSwitcher)
        mImageSwitcher?.setFactory(this)
        mImageSwitcher?.setOnClickListener { viewModel.onPromotionSwitchRequested() }

        titleView = view.findViewById(R.id.imageSwitcher_title)
        descriptionView = view.findViewById(R.id.imageSwitcher_description)
        indicatorLayout = view.findViewById(R.id.indicatorLayout)
        parentRecyclerView = view.findViewById(R.id.recyclerView_mainFragment)
        parentRecyclerView.layoutManager = LinearLayoutManager(context)

        val promotionInfo = view.findViewById<ImageView>(R.id.promotion_info)
        promotionInfo.setOnClickListener {
            openPromotionDetails(viewModel.uiState.value)
        }

        observeUiState()
        observeEffects()
        viewModel.loadInitialData()

        visibilityChangeListener?.onToggleBottomBarVisibility(true)
        return view
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    private fun observeEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is MainUiEffect.ShowMessage -> {
                            Toast.makeText(requireContext(), effect.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun renderState(state: MainUiState) {
        if (state.categories.isNotEmpty()) {
            parentRecyclerView.adapter = ParentAdapter(state.categories, requireContext())
        }

        if (state.promotions.isEmpty()) {
            return
        }

        val safeIndex = state.selectedPromotionIndex.coerceIn(0, state.promotions.lastIndex)
        val promotion = state.promotions[safeIndex]
        titleView.text = promotion.Name
        descriptionView.text = promotion.Short_description
        Picasso.get()
            .load(promotion.image)
            .placeholder(R.drawable.new_year)
            .error(R.drawable.new_year)
            .into(mImageSwitcher?.currentView as ImageView)

        updateIndicators(state.promotions.size, safeIndex)
    }

    private fun updateIndicators(
        totalCount: Int,
        selectedIndex: Int,
    ) {
        if (indicatorLayout == null) return

        if (lastPromotionCount != totalCount) {
            indicatorLayout?.removeAllViews()
            repeat(totalCount) {
                val indicator = View(context)
                val params =
                    LinearLayout.LayoutParams(
                        resources.getDimensionPixelSize(R.dimen.indicator_size),
                        resources.getDimensionPixelSize(R.dimen.indicator_size),
                    )
                params.rightMargin = 6
                indicator.layoutParams = params
                indicatorLayout?.addView(indicator)
            }
            lastPromotionCount = totalCount
        }

        for (i in 0 until indicatorLayout!!.childCount) {
            val indicator = indicatorLayout!!.getChildAt(i)
            val colorId = if (i == selectedIndex) activeIndicatorColor else inactiveIndicatorColor
            indicator.setBackgroundColor(ContextCompat.getColor(requireContext(), colorId))
        }
    }

    private fun openPromotionDetails(state: MainUiState) {
        if (state.promotions.isEmpty()) return
        val safeIndex = state.selectedPromotionIndex.coerceIn(0, state.promotions.lastIndex)
        val selectedPromotion = state.promotions[safeIndex]
        val bundle =
            Bundle().apply {
                putInt("id_promotion", selectedPromotion.id)
                putString("image", selectedPromotion.image)
                putString("name", selectedPromotion.Name)
                putString("description", selectedPromotion.Description)
            }
        val bottomSheet = PromotionDetailBottomSheet()
        bottomSheet.arguments = bundle
        bottomSheet.show(parentFragmentManager, bottomSheet.tag)
    }

    companion object {
        @JvmStatic
        fun newInstance(
            param1: String,
            param2: String,
        ) = mainFragment().apply {
            arguments =
                Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
        }
    }

    override fun makeView(): View {
        val imageView = ImageView(context)
        imageView.layoutParams =
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            )
        imageView.scaleType = ImageView.ScaleType.FIT_XY
        return imageView
    }
}
