package suai.lokteva.coffein.feature.profile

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
import suai.lokteva.coffein.domain.profile.ProfileRepository
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel
    @Inject
    constructor(
        private val profileRepository: ProfileRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(ProfileUiState())
        val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

        private val _effects = MutableSharedFlow<ProfileUiEffect>()
        val effects: SharedFlow<ProfileUiEffect> = _effects.asSharedFlow()

        fun loadProfile() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                runCatching {
                    profileRepository.loadUserProfile()
                }.onSuccess { profile ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            email = profile.email,
                            avatarUrl = profile.avatarUrl,
                            favoritesCount = profile.favoritesCount,
                        )
                    }
                }.onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    _effects.emit(ProfileUiEffect.ShowMessage(ErrorMessageMapper.mainLoadError(error)))
                }
            }
        }

        fun toggleEmailEditing() {
            _uiState.update { it.copy(isEditingEmail = !it.isEditingEmail) }
        }

        fun saveEmail(newEmail: String) {
            if (newEmail.isBlank()) {
                viewModelScope.launch {
                    _effects.emit(ProfileUiEffect.ShowMessage("Email не может быть пустым"))
                }
                return
            }

            viewModelScope.launch {
                runCatching {
                    profileRepository.updateEmail(newEmail)
                }.onSuccess {
                    _uiState.update {
                        it.copy(email = newEmail, isEditingEmail = false)
                    }
                    _effects.emit(ProfileUiEffect.ShowMessage("Email успешно сменён"))
                }.onFailure {
                    _effects.emit(ProfileUiEffect.ShowMessage("При смене email произошла ошибка"))
                }
            }
        }

        fun togglePasswordEditing() {
            _uiState.update { it.copy(isEditingPassword = !it.isEditingPassword) }
        }

        fun savePassword(newPassword: String) {
            if (newPassword.isBlank()) {
                viewModelScope.launch {
                    _effects.emit(ProfileUiEffect.ShowMessage("Пароль не может быть пустым"))
                }
                return
            }

            viewModelScope.launch {
                runCatching {
                    profileRepository.updatePassword(newPassword)
                }.onSuccess {
                    _uiState.update { it.copy(isEditingPassword = false) }
                    _effects.emit(ProfileUiEffect.ShowMessage("Пароль успешно сменён"))
                }.onFailure {
                    _effects.emit(ProfileUiEffect.ShowMessage("При смене пароля произошла ошибка"))
                }
            }
        }

        fun openFavorites() {
            viewModelScope.launch {
                _effects.emit(ProfileUiEffect.NavigateToFavorites)
            }
        }

        fun logout() {
            viewModelScope.launch {
                runCatching {
                    profileRepository.logout()
                }
                _effects.emit(ProfileUiEffect.Logout)
            }
        }
    }
