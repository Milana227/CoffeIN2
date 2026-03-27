package suai.lokteva.coffein.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.squareup.picasso.Picasso
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import suai.lokteva.coffein.OnVisibilityChangeListener
import suai.lokteva.coffein.R
import suai.lokteva.coffein.UserSession
import suai.lokteva.coffein.core.di.PreferencesKeys
import suai.lokteva.coffein.feature.profile.ProfileUiEffect
import suai.lokteva.coffein.feature.profile.ProfileViewModel

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class PersonFragment : Fragment() {
    private var param1: String? = null
    private var param2: String? = null
    private var visibilityChangeListener: OnVisibilityChangeListener? = null

    private val viewModel: ProfileViewModel by viewModels()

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
    ): View {
        val view = inflater.inflate(R.layout.fragment_person, container, false)
        val favoriteView: CardView = view.findViewById(R.id.favorites_layout)
        val backIcon: ImageView = view.findViewById(R.id.exitIcon)
        val backText: TextView = view.findViewById(R.id.exitText)
        val countProductsTextView: TextView = view.findViewById(R.id.countProduct)
        val emailEditText: EditText = view.findViewById(R.id.email_editText)
        val passwordEditText: EditText = view.findViewById(R.id.password_editText)
        val emailChange: ImageView = view.findViewById(R.id.email_change)
        val passwordChange: ImageView = view.findViewById(R.id.password_change)
        val imageUser: ImageView = view.findViewById(R.id.image_user)

        observeState(
            countProductsTextView = countProductsTextView,
            emailEditText = emailEditText,
            passwordEditText = passwordEditText,
            emailChange = emailChange,
            passwordChange = passwordChange,
            imageUser = imageUser,
        )
        observeEffects()

        if (!UserSession.isAnonymous) {
            viewModel.loadProfile()
        } else {
            countProductsTextView.text = "0 товаров"
        }

        favoriteView.setOnClickListener {
            viewModel.openFavorites()
        }

        emailChange.setOnClickListener {
            if (UserSession.isAnonymous) return@setOnClickListener
            if (viewModel.uiState.value.isEditingEmail) {
                viewModel.saveEmail(emailEditText.text.toString().trim().replace("\"", ""))
            } else {
                viewModel.toggleEmailEditing()
            }
        }

        passwordChange.setOnClickListener {
            if (UserSession.isAnonymous) return@setOnClickListener
            if (viewModel.uiState.value.isEditingPassword) {
                viewModel.savePassword(passwordEditText.text.toString().trim())
            } else {
                viewModel.togglePasswordEditing()
            }
        }

        backIcon.setOnClickListener { viewModel.logout() }
        backText.setOnClickListener { viewModel.logout() }

        return view
    }

    private fun observeState(
        countProductsTextView: TextView,
        emailEditText: EditText,
        passwordEditText: EditText,
        emailChange: ImageView,
        passwordChange: ImageView,
        imageUser: ImageView,
    ) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (!state.isEditingEmail && emailEditText.text.toString() != state.email) {
                        emailEditText.setText(state.email)
                    }
                    countProductsTextView.text = "${state.favoritesCount} товаров"

                    emailChange.setImageResource(
                        if (state.isEditingEmail) R.drawable.save else R.drawable.ic_edit,
                    )
                    emailEditText.isFocusable = state.isEditingEmail
                    emailEditText.isFocusableInTouchMode = state.isEditingEmail
                    if (!state.isEditingEmail) {
                        emailEditText.clearFocus()
                    }

                    passwordChange.setImageResource(
                        if (state.isEditingPassword) R.drawable.save else R.drawable.ic_edit,
                    )
                    passwordEditText.isFocusable = state.isEditingPassword
                    passwordEditText.isFocusableInTouchMode = state.isEditingPassword
                    if (!state.isEditingPassword) {
                        passwordEditText.clearFocus()
                    }

                    if (state.avatarUrl.isNotEmpty()) {
                        Picasso.get()
                            .load(state.avatarUrl)
                            .placeholder(R.drawable.person)
                            .error(R.drawable.person)
                            .into(imageUser)
                    }
                }
            }
        }
    }

    private fun observeEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is ProfileUiEffect.ShowMessage -> {
                            Toast.makeText(requireContext(), effect.message, Toast.LENGTH_SHORT).show()
                        }

                        ProfileUiEffect.NavigateToFavorites -> {
                            findNavController().navigate(R.id.favoriteFragment)
                        }

                        ProfileUiEffect.Logout -> {
                            exit()
                        }
                    }
                }
            }
        }
    }

    private fun exit() {
        val options =
            navOptions {
                popUpTo(R.id.mainFragment) { inclusive = true }
            }
        findNavController().navigate(R.id.authorizationFragment, null, options)
        visibilityChangeListener?.onToggleBottomBarVisibility(false)

        val sharedPreferences =
            requireActivity().getSharedPreferences(
                PreferencesKeys.AUTH_PREFS,
                Context.MODE_PRIVATE,
            )
        sharedPreferences.edit().clear().apply()
    }

    companion object {
        @JvmStatic
        fun newInstance(
            param1: String,
            param2: String,
        ) = PersonFragment().apply {
            arguments =
                Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
        }
    }
}
