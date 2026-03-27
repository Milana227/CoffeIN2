package suai.lokteva.coffein.data.registration

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import suai.lokteva.coffein.dataBaseTableClass.Avatar
import suai.lokteva.coffein.dataBaseTableClass.UserImage
import suai.lokteva.coffein.domain.registration.RegistrationRepository

class SupabaseRegistrationRepository(
    private val postgrest: Postgrest,
    private val auth: Auth,
) : RegistrationRepository {
    override suspend fun register(
        email: String,
        password: String,
    ): String {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }

        val userId =
            auth.currentIdentitiesOrNull()
                ?.firstOrNull()
                ?.userId
                ?: throw IllegalStateException("Не удалось получить id пользователя после регистрации")

        return userId
    }

    override suspend fun getRandomAvatarUrl(): String {
        val avatars =
            postgrest.from("Avatars")
                .select()
                .decodeList<Avatar>()
                .shuffled()

        return avatars.firstOrNull()?.image_url.orEmpty()
    }

    override suspend fun createUserImageRecord(
        userId: String,
        imageUrl: String,
    ) {
        postgrest.from("UserImage").insert(UserImage(id_user = userId, image_url = imageUrl))
    }
}
