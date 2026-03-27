package suai.lokteva.coffein.feature.auth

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
import suai.lokteva.coffein.core.presentation.ErrorMessageMapper
import suai.lokteva.coffein.domain.auth.AuthRepository
import suai.lokteva.coffein.domain.auth.CredentialsStore
import javax.inject.Inject

data class AuthorizationUiState(
    val email: String = "",
    val password: String = "",
    val remember: Boolean = false,
    val isLoading: Boolean = false,
)

sealed interface AuthorizationEffect {
    data class ShowMessage(val message: String) : AuthorizationEffect

    data class NavigateToMain(val isAnonymous: Boolean) : AuthorizationEffect
}

@HiltViewModel
class AuthorizationViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
        private val credentialsStore: CredentialsStore,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(AuthorizationUiState())
        val uiState: StateFlow<AuthorizationUiState> = _uiState.asStateFlow()

        private val _effects = MutableSharedFlow<AuthorizationEffect>()
        val effects: SharedFlow<AuthorizationEffect> = _effects.asSharedFlow()

        fun preloadSavedCredentials() {
            val savedCredentials = credentialsStore.load()
            _uiState.update {
                it.copy(
                    email = savedCredentials.email,
                    password = savedCredentials.password,
                    remember = savedCredentials.remember,
                )
            }
        }

        fun tryAutoSignIn() {
            val state = _uiState.value
            if (state.remember && state.email.isNotBlank() && state.password.isNotBlank()) {
                signIn(state.email, state.password)
            }
        }

        fun updateRemember(remember: Boolean) {
            _uiState.update { it.copy(remember = remember) }
        }

        fun signIn(
            email: String,
            password: String,
        ) {
            if (email.isBlank() || password.isBlank()) {
                viewModelScope.launch {
                    _effects.emit(AuthorizationEffect.ShowMessage("Заполните email и пароль"))
                }
                return
            }

            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                runCatching {
                    authRepository.signIn(email, password)
                }.onSuccess {
                    if (_uiState.value.remember) {
                        credentialsStore.save(email, password, remember = true)
                    } else {
                        credentialsStore.clear()
                    }
                    _effects.emit(AuthorizationEffect.ShowMessage("Добро пожаловать"))
                    _effects.emit(AuthorizationEffect.NavigateToMain(isAnonymous = false))
                }.onFailure { error ->
                    _effects.emit(
                        AuthorizationEffect.ShowMessage(ErrorMessageMapper.authSignInError(error)),
                    )
                }
                _uiState.update { it.copy(isLoading = false) }
            }
        }

        fun signInAnonymously() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                runCatching {
                    authRepository.signInAnonymously()
                }.onSuccess {
                    _effects.emit(AuthorizationEffect.ShowMessage("Вы вошли как анонимный пользователь"))
                    _effects.emit(AuthorizationEffect.NavigateToMain(isAnonymous = true))
                }.onFailure { error ->
                    _effects.emit(
                        AuthorizationEffect.ShowMessage(ErrorMessageMapper.authAnonymousError(error)),
                    )
                }
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
