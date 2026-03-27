package suai.lokteva.coffein.data.profile

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import suai.lokteva.coffein.dataBaseTableClass.Favorites
import suai.lokteva.coffein.dataBaseTableClass.UserImage
import suai.lokteva.coffein.domain.profile.ProfileRepository
import suai.lokteva.coffein.domain.profile.UserProfile

class SupabaseProfileRepository(
    private val postgrest: Postgrest,
    private val auth: Auth,
) : ProfileRepository {
    override suspend fun loadUserProfile(): UserProfile {
        val userId = currentUserId() ?: throw IllegalStateException("Пользователь не авторизован")
        val email = extractCurrentEmail()

        val avatarUrl =
            runCatching {
                postgrest.from("UserImage")
                    .select(columns = Columns.list("id_user", "image_url")) {
                        filter { eq("id_user", userId) }
                    }
                    .decodeSingle<UserImage>()
                    .image_url
            }.getOrDefault("")

        val favoritesCount =
            runCatching {
                postgrest.from("Favorites")
                    .select(columns = Columns.list("id_product", "id_users")) {
                        filter { eq("id_users", userId) }
                    }
                    .decodeList<Favorites>()
                    .size
            }.getOrDefault(0)

        return UserProfile(
            userId = userId,
            email = email,
            avatarUrl = avatarUrl,
            favoritesCount = favoritesCount,
        )
    }

    override suspend fun updateEmail(newEmail: String) {
        auth.updateUser {
            email = newEmail
        }
    }

    override suspend fun updatePassword(newPassword: String) {
        auth.updateUser {
            password = newPassword
        }
    }

    override suspend fun logout() {
        auth.signOut()
    }

    override fun currentUserId(): String? {
        val userInfo = auth.currentUserOrNull()?.toString().orEmpty()
        return userInfo
            .split(", ")
            .firstOrNull { it.startsWith("id=") }
            ?.substringAfter("id=")
    }

    private fun extractCurrentEmail(): String {
        val userInfo = auth.currentUserOrNull()?.toString().orEmpty()
        return userInfo
            .split(", ")
            .firstOrNull { it.startsWith("email=") }
            ?.substringAfter("email=")
            ?.replace("\"", "")
            .orEmpty()
    }
}
