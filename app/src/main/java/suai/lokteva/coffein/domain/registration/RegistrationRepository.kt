package suai.lokteva.coffein.domain.registration

interface RegistrationRepository {
    suspend fun register(
        email: String,
        password: String,
    ): String

    suspend fun getRandomAvatarUrl(): String

    suspend fun createUserImageRecord(
        userId: String,
        imageUrl: String,
    )
}
