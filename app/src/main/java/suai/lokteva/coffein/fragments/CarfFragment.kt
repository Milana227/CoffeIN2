package suai.lokteva.coffein.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import suai.lokteva.coffein.R
import suai.lokteva.coffein.adapters.CartItemAdapter
import suai.lokteva.coffein.bottomSheets.CheckBottomSheet
import suai.lokteva.coffein.feature.basket.BasketUiEffect
import suai.lokteva.coffein.feature.basket.BasketUiState
import suai.lokteva.coffein.feature.basket.BasketViewModel

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [CarfFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
@AndroidEntryPoint
class CarfFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var cartRecyclerView: RecyclerView
    private lateinit var totalPriceText: TextView
    private lateinit var placeOrderText: TextView

    private val viewModel: BasketViewModel by viewModels()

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
        val view = inflater.inflate(R.layout.fragment_carf, container, false)
        cartRecyclerView = view.findViewById(R.id.cart_recyclerView)
        totalPriceText = view.findViewById(R.id.totalSumm)
        placeOrderText = view.findViewById(R.id.place_an_order)

        cartRecyclerView.layoutManager = LinearLayoutManager(view.context)
        placeOrderText.setOnClickListener { viewModel.placeOrder() }

        observeUiState()
        observeEffects()
        viewModel.loadBasket()
        return view
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state -> renderState(state) }
            }
        }
    }

    private fun observeEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is BasketUiEffect.ShowMessage -> {
                            Toast.makeText(requireContext(), effect.message, Toast.LENGTH_SHORT).show()
                        }
                        is BasketUiEffect.OpenCheckout -> {
                            val bottomSheet = CheckBottomSheet()
                            bottomSheet.setItems(effect.items)
                            bottomSheet.show(parentFragmentManager, bottomSheet.tag)
                        }
                        BasketUiEffect.OrderCompleted -> {
                            Toast.makeText(requireContext(), "Заказ оформлен", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun renderState(state: BasketUiState) {
        totalPriceText.text = "${state.totalPrice} руб."
        placeOrderText.isEnabled = !state.isSubmittingOrder
        cartRecyclerView.adapter =
            CartItemAdapter(
                dataset = state.items,
                onIncrease = viewModel::onIncreaseAmount,
                onDecrease = viewModel::onDecreaseAmount,
                onDelete = viewModel::onDeleteItem,
            )
    }

    companion object {
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(
            param1: String,
            param2: String,
        ) = CarfFragment().apply {
            arguments =
                Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
        }
    }
}
