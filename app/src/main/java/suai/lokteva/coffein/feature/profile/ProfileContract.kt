package suai.lokteva.coffein.feature.profile

data class ProfileUiState(
    val isLoading: Boolean = false,
    val email: String = "",
    val avatarUrl: String = "",
    val favoritesCount: Int = 0,
    val isEditingEmail: Boolean = false,
    val isEditingPassword: Boolean = false,
)

sealed interface ProfileUiEffect {
    data class ShowMessage(val message: String) : ProfileUiEffect

    data object NavigateToFavorites : ProfileUiEffect

    data object Logout : ProfileUiEffect
}
