package suai.lokteva.coffein.data.auth

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.providers.builtin.Email
import suai.lokteva.coffein.domain.auth.AuthRepository

class SupabaseAuthRepository(
    private val auth: Auth,
) : AuthRepository {
    override suspend fun signIn(
        email: String,
        password: String,
    ) {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signInAnonymously() {
        auth.signInAnonymously()
    }
}
