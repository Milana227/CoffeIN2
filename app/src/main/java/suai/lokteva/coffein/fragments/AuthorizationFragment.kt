package suai.lokteva.coffein.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import suai.lokteva.coffein.R
import suai.lokteva.coffein.UserSession
import suai.lokteva.coffein.feature.auth.AuthorizationEffect
import suai.lokteva.coffein.feature.auth.AuthorizationViewModel

// TODO: Rename parameter arguments, choose names that match
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class AuthorizationFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var remember: CheckBox
    private lateinit var emailField: EditText
    private lateinit var passwordField: EditText
    private lateinit var signInButton: Button

    private val viewModel: AuthorizationViewModel by viewModels()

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
        val view = inflater.inflate(R.layout.fragment_authorization, container, false)
        signInButton = view.findViewById(R.id.signIn)
        remember = view.findViewById(R.id.remember_me)
        emailField = view.findViewById(R.id.email_authorization)
        passwordField = view.findViewById(R.id.password_authorization)

        viewModel.preloadSavedCredentials()
        viewModel.tryAutoSignIn()

        signInButton.setOnClickListener {
            viewModel.signIn(
                email = emailField.text.toString().trim(),
                password = passwordField.text.toString().trim(),
            )
        }
        val signUp: TextView = view.findViewById(R.id.signUp)
        signUp.setOnClickListener {
            val navController = findNavController()
            navController.navigate(R.id.registrationFragment)
        }
        val signInAnon: TextView = view.findViewById(R.id.signInAnonim)
        signInAnon.setOnClickListener {
            viewModel.signInAnonymously()
        }

        remember.setOnCheckedChangeListener { _, isChecked ->
            viewModel.updateRemember(isChecked)
        }

        observeUiState()
        observeEffects()

        return view
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (emailField.text.toString() != state.email) {
                        emailField.setText(state.email)
                    }
                    if (passwordField.text.toString() != state.password) {
                        passwordField.setText(state.password)
                    }
                    if (remember.isChecked != state.remember) {
                        remember.isChecked = state.remember
                    }
                    signInButton.isEnabled = !state.isLoading
                }
            }
        }
    }

    private fun observeEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is AuthorizationEffect.ShowMessage -> {
                            Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                        }
                        is AuthorizationEffect.NavigateToMain -> {
                            UserSession.isAnonymous = effect.isAnonymous
                            val navController = findNavController()
                            val options =
                                navOptions {
                                    popUpTo(R.id.authorizationFragment) { inclusive = true }
                                }
                            navController.navigate(R.id.mainFragment, null, options)
                        }
                    }
                }
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(
            param1: String,
            param2: String,
        ) = AuthorizationFragment().apply {
            arguments =
                Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
        }
    }
}
