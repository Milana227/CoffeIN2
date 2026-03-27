package suai.lokteva.coffein.domain.auth

interface AuthRepository {
    suspend fun signIn(
        email: String,
        password: String,
    )

    suspend fun signInAnonymously()
}
