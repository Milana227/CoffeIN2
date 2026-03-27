package suai.lokteva.coffein.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import suai.lokteva.coffein.R
import suai.lokteva.coffein.feature.registration.RegistrationUiEffect
import suai.lokteva.coffein.feature.registration.RegistrationViewModel

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class RegistrationFragment : Fragment() {
    private var param1: String? = null
    private var param2: String? = null

    private val viewModel: RegistrationViewModel by viewModels()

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
        val view = inflater.inflate(R.layout.fragment_registration, container, false)
        val signUp: Button = view.findViewById(R.id.signUpR)
        val emailInput: EditText = view.findViewById(R.id.email_registration)
        val password1Input: EditText = view.findViewById(R.id.password1_registration)
        val password2Input: EditText = view.findViewById(R.id.password2_registration)
        val signIn: TextView = view.findViewById(R.id.backSignIn)

        observeEffects()

        signUp.setOnClickListener {
            viewModel.register(
                email = emailInput.text.toString(),
                password1 = password1Input.text.toString(),
                password2 = password2Input.text.toString(),
            )
        }

        signIn.setOnClickListener {
            viewModel.backToSignIn()
        }

        return view
    }

    private fun observeEffects() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is RegistrationUiEffect.ShowMessage -> {
                            Toast.makeText(requireContext(), effect.message, Toast.LENGTH_SHORT).show()
                        }

                        RegistrationUiEffect.NavigateBack -> {
                            findNavController().popBackStack()
                        }

                        RegistrationUiEffect.NavigateToMain -> {
                            val options =
                                navOptions {
                                    popUpTo(R.id.authorizationFragment) { inclusive = true }
                                }
                            findNavController().navigate(R.id.mainFragment, null, options)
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
        ) = RegistrationFragment().apply {
            arguments =
                Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
        }
    }
}
