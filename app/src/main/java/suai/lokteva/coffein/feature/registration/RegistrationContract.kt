package suai.lokteva.coffein.feature.registration

data class RegistrationUiState(
    val isLoading: Boolean = false,
)

sealed interface RegistrationUiEffect {
    data class ShowMessage(val message: String) : RegistrationUiEffect

    data object NavigateToMain : RegistrationUiEffect

    data object NavigateBack : RegistrationUiEffect
}
