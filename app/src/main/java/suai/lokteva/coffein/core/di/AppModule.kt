package suai.lokteva.coffein.core.di

import android.content.Context
import android.content.SharedPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import suai.lokteva.coffein.SupabaseClient
import suai.lokteva.coffein.data.auth.SharedPrefsCredentialsStore
import suai.lokteva.coffein.data.auth.SupabaseAuthRepository
import suai.lokteva.coffein.data.basket.SupabaseBasketRepository
import suai.lokteva.coffein.data.main.SupabaseMainRepository
import suai.lokteva.coffein.data.menu.SupabaseMenuRepository
import suai.lokteva.coffein.data.profile.SupabaseProfileRepository
import suai.lokteva.coffein.data.registration.SupabaseRegistrationRepository
import suai.lokteva.coffein.domain.auth.AuthRepository
import suai.lokteva.coffein.domain.auth.CredentialsStore
import suai.lokteva.coffein.domain.basket.BasketRepository
import suai.lokteva.coffein.domain.main.MainRepository
import suai.lokteva.coffein.domain.menu.MenuRepository
import suai.lokteva.coffein.domain.profile.ProfileRepository
import suai.lokteva.coffein.domain.registration.RegistrationRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideAuth(): Auth = SupabaseClient.auth

    @Provides
    @Singleton
    fun providePostgrest(): Postgrest = SupabaseClient.client.postgrest

    @Provides
    @Singleton
    fun provideAuthRepository(auth: Auth): AuthRepository = SupabaseAuthRepository(auth)

    @Provides
    @Singleton
    fun provideMainRepository(
        postgrest: Postgrest,
        auth: Auth,
    ): MainRepository {
        return SupabaseMainRepository(postgrest, auth)
    }

    @Provides
    @Singleton
    fun provideMenuRepository(
        postgrest: Postgrest,
        auth: Auth,
    ): MenuRepository {
        return SupabaseMenuRepository(postgrest, auth)
    }

    @Provides
    @Singleton
    fun provideBasketRepository(
        postgrest: Postgrest,
        auth: Auth,
    ): BasketRepository {
        return SupabaseBasketRepository(postgrest, auth)
    }

    @Provides
    @Singleton
    fun provideProfileRepository(
        postgrest: Postgrest,
        auth: Auth,
    ): ProfileRepository {
        return SupabaseProfileRepository(postgrest, auth)
    }

    @Provides
    @Singleton
    fun provideRegistrationRepository(
        postgrest: Postgrest,
        auth: Auth,
    ): RegistrationRepository {
        return SupabaseRegistrationRepository(postgrest, auth)
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(
        @ApplicationContext context: Context,
    ): SharedPreferences {
        return context.getSharedPreferences(PreferencesKeys.AUTH_PREFS, Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    fun provideCredentialsStore(sharedPreferences: SharedPreferences): CredentialsStore {
        return SharedPrefsCredentialsStore(sharedPreferences)
    }
}
