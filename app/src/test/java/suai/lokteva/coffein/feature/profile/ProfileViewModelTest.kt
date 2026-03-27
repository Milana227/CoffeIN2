package suai.lokteva.coffein.feature.profile

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import suai.lokteva.coffein.domain.profile.ProfileRepository
import suai.lokteva.coffein.domain.profile.UserProfile

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadProfile_success_updatesState() =
        runTest {
            val repository =
                FakeProfileRepository(
                    profile =
                        UserProfile(
                            userId = "user-1",
                            email = "test@example.com",
                            avatarUrl = "https://example.com/avatar.jpg",
                            favoritesCount = 3,
                        ),
                )
            val viewModel = ProfileViewModel(repository)

            viewModel.loadProfile()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("test@example.com", state.email)
            assertEquals("https://example.com/avatar.jpg", state.avatarUrl)
            assertEquals(3, state.favoritesCount)
            assertFalse(state.isLoading)
        }

    @Test
    fun saveEmail_blank_emitsValidationMessage() =
        runTest {
            val viewModel = ProfileViewModel(FakeProfileRepository())
            val effectDeferred = async { viewModel.effects.first() }

            viewModel.saveEmail("   ")
            advanceUntilIdle()

            val effect = effectDeferred.await()
            assertEquals(
                ProfileUiEffect.ShowMessage("Email не может быть пустым"),
                effect,
            )
        }

    @Test
    fun savePassword_blank_emitsValidationMessage() =
        runTest {
            val viewModel = ProfileViewModel(FakeProfileRepository())
            val effectDeferred = async { viewModel.effects.first() }

            viewModel.savePassword("")
            advanceUntilIdle()

            val effect = effectDeferred.await()
            assertEquals(
                ProfileUiEffect.ShowMessage("Пароль не может быть пустым"),
                effect,
            )
        }

    @Test
    fun toggleEmailEditing_switchesFlag() {
        val viewModel = ProfileViewModel(FakeProfileRepository())
        assertFalse(viewModel.uiState.value.isEditingEmail)

        viewModel.toggleEmailEditing()
        assertTrue(viewModel.uiState.value.isEditingEmail)
    }

    @Test
    fun logout_emitsLogoutEffect() =
        runTest {
            val viewModel = ProfileViewModel(FakeProfileRepository())
            val effectDeferred = async { viewModel.effects.first() }

            viewModel.logout()
            advanceUntilIdle()

            assertEquals(ProfileUiEffect.Logout, effectDeferred.await())
        }

    private class FakeProfileRepository(
        private val profile: UserProfile =
            UserProfile(
                userId = "user-1",
                email = "",
                avatarUrl = "",
                favoritesCount = 0,
            ),
    ) : ProfileRepository {
        override suspend fun loadUserProfile(): UserProfile = profile

        override suspend fun updateEmail(newEmail: String) = Unit

        override suspend fun updatePassword(newPassword: String) = Unit

        override suspend fun logout() = Unit

        override fun currentUserId(): String? = profile.userId
    }
}
