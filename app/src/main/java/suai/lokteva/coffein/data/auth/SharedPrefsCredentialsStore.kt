package suai.lokteva.coffein.data.auth

import android.content.SharedPreferences
import suai.lokteva.coffein.domain.auth.CredentialsStore
import suai.lokteva.coffein.domain.auth.SavedCredentials

class SharedPrefsCredentialsStore(
    private val sharedPreferences: SharedPreferences,
) : CredentialsStore {
    override fun load(): SavedCredentials {
        return SavedCredentials(
            email = sharedPreferences.getString(KEY_EMAIL, "").orEmpty(),
            password = sharedPreferences.getString(KEY_PASSWORD, "").orEmpty(),
            remember = sharedPreferences.getBoolean(KEY_REMEMBER, false),
        )
    }

    override fun save(
        email: String,
        password: String,
        remember: Boolean,
    ) {
        sharedPreferences.edit()
            .putString(KEY_EMAIL, email)
            .putString(KEY_PASSWORD, password)
            .putBoolean(KEY_REMEMBER, remember)
            .apply()
    }

    override fun clear() {
        sharedPreferences.edit()
            .remove(KEY_EMAIL)
            .remove(KEY_PASSWORD)
            .putBoolean(KEY_REMEMBER, false)
            .apply()
    }

    private companion object {
        const val KEY_EMAIL = "email"
        const val KEY_PASSWORD = "password"
        const val KEY_REMEMBER = "remember"
    }
}
