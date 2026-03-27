package suai.lokteva.coffein.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import suai.lokteva.coffein.R
import suai.lokteva.coffein.adapters.ChildAdapter
import suai.lokteva.coffein.feature.menu.CategoryMenuUiEffect
import suai.lokteva.coffein.feature.menu.CategoryMenuViewModel

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [CategoryMenuFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
@AndroidEntryPoint
class CategoryMenuFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var buttonBack: TextView
    private lateinit var idCategory: String
    private lateinit var categoryView: RecyclerView
    private val viewModel: CategoryMenuViewModel by viewModels()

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
        val view = inflater.inflate(R.layout.fragment_category_menu, container, false)
        categoryView = view.findViewById(R.id.recyclerView_categories_item)
        categoryView.layoutManager = GridLayoutManager(view.context, 2)
        buttonBack = view.findViewById(R.id.back_to_menu_button)
        buttonBack.setOnClickListener { onBackClick(it) }
        arguments?.let {
            val nameCategory: TextView = view.findViewById(R.id.name_category_fr)
            nameCategory.text = it.getString("categoryName")
            val imageCategory: ImageView = view.findViewById(R.id.image_category)
            Picasso.get()
                .load(it.getString("categoryImage"))
                .placeholder(R.drawable.new_year)
                .error(R.drawable.new_year)
                .into(imageCategory)
            idCategory = it.getInt("categoryId").toString()
        }
        observeUiState()
        observeEffects()
        viewModel.loadProducts(idCategory)
        return view
    }

    companion object {
        @JvmStatic
        fun newInstance(
            param1: String,
            param2: String,
        ) = CategoryMenuFragment().apply {
            arguments =
                Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
        }
    }

    private fun onBackClick(view: View) {
        val navController = findNavController()
        navController.popBackStack()
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    categoryView.adapter = ChildAdapter(state.products, requireContext())
                }
            }
        }
    }

    private fun observeEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is CategoryMenuUiEffect.ShowMessage -> {
                            Toast.makeText(requireContext(), effect.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}
