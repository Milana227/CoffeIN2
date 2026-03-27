package suai.lokteva.coffein.feature.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import suai.lokteva.coffein.domain.registration.RegistrationRepository
import javax.inject.Inject

@HiltViewModel
class RegistrationViewModel
    @Inject
    constructor(
        private val registrationRepository: RegistrationRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(RegistrationUiState())
        val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

        private val _effects = MutableSharedFlow<RegistrationUiEffect>()
        val effects: SharedFlow<RegistrationUiEffect> = _effects.asSharedFlow()

        fun register(
            email: String,
            password1: String,
            password2: String,
        ) {
            val normalizedEmail = email.trim()
            val normalizedPassword1 = password1.trim()
            val normalizedPassword2 = password2.trim()

            if (normalizedPassword1 != normalizedPassword2) {
                viewModelScope.launch {
                    _effects.emit(RegistrationUiEffect.ShowMessage("Пароли не совпадают"))
                }
                return
            }

            if (normalizedEmail.isEmpty() || normalizedPassword1.isEmpty()) {
                viewModelScope.launch {
                    _effects.emit(RegistrationUiEffect.ShowMessage("Заполните поля"))
                }
                return
            }

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                runCatching {
                    val userId = registrationRepository.register(normalizedEmail, normalizedPassword1)
                    val avatarUrl = registrationRepository.getRandomAvatarUrl()
                    if (avatarUrl.isNotEmpty()) {
                        registrationRepository.createUserImageRecord(userId, avatarUrl)
                    }
                }.onSuccess {
                    _effects.emit(RegistrationUiEffect.NavigateToMain)
                }.onFailure { error ->
                    _effects.emit(
                        RegistrationUiEffect.ShowMessage("Ошибка при создании: ${error.message.orEmpty()}"),
                    )
                }
                _uiState.update { it.copy(isLoading = false) }
            }
        }

        fun backToSignIn() {
            viewModelScope.launch {
                _effects.emit(RegistrationUiEffect.NavigateBack)
            }
        }
    }
