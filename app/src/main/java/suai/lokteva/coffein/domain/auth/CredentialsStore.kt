package suai.lokteva.coffein.domain.auth

data class SavedCredentials(
    val email: String,
    val password: String,
    val remember: Boolean,
)

interface CredentialsStore {
    fun load(): SavedCredentials

    fun save(
        email: String,
        password: String,
        remember: Boolean,
    )

    fun clear()
}
