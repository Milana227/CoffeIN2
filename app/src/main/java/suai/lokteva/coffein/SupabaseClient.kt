package suai.lokteva.coffein

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {
    private fun requireConfig(
        value: String,
        fieldName: String,
    ): String {
        require(value.isNotBlank()) {
            "Missing $fieldName. Set it in local.properties or gradle.properties."
        }
        return value
    }

    val client =
        createSupabaseClient(
            supabaseUrl = requireConfig(BuildConfig.SUPABASE_URL, "SUPABASE_URL"),
            supabaseKey = requireConfig(BuildConfig.SUPABASE_KEY, "SUPABASE_KEY"),
        ) {
            install(Postgrest)
            install(Auth)
        }
    val auth get() = client.auth
}
