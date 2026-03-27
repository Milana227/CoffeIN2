package suai.lokteva.coffein.domain.profile

interface ProfileRepository {
    suspend fun loadUserProfile(): UserProfile

    suspend fun updateEmail(newEmail: String)

    suspend fun updatePassword(newPassword: String)

    suspend fun logout()

    fun currentUserId(): String?
}

data class UserProfile(
    val userId: String,
    val email: String,
    val avatarUrl: String,
    val favoritesCount: Int,
)
