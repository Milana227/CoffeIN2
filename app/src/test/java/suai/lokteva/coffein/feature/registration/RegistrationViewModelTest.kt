package suai.lokteva.coffein.feature.registration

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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import suai.lokteva.coffein.domain.registration.RegistrationRepository

@OptIn(ExperimentalCoroutinesApi::class)
class RegistrationViewModelTest {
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
    fun register_passwordMismatch_emitsMessage() =
        runTest {
            val viewModel = RegistrationViewModel(FakeRegistrationRepository())
            val effectDeferred = async { viewModel.effects.first() }

            viewModel.register("mail@test.com", "123", "456")
            advanceUntilIdle()

            assertEquals(
                RegistrationUiEffect.ShowMessage("Пароли не совпадают"),
                effectDeferred.await(),
            )
        }

    @Test
    fun register_emptyFields_emitsMessage() =
        runTest {
            val viewModel = RegistrationViewModel(FakeRegistrationRepository())
            val effectDeferred = async { viewModel.effects.first() }

            viewModel.register("", "", "")
            advanceUntilIdle()

            assertEquals(
                RegistrationUiEffect.ShowMessage("Заполните поля"),
                effectDeferred.await(),
            )
        }

    @Test
    fun register_success_emitsNavigateToMain() =
        runTest {
            val viewModel = RegistrationViewModel(FakeRegistrationRepository())
            val effectDeferred = async { viewModel.effects.first() }

            viewModel.register("mail@test.com", "123456", "123456")
            advanceUntilIdle()

            assertEquals(RegistrationUiEffect.NavigateToMain, effectDeferred.await())
        }

    @Test
    fun register_error_emitsErrorMessage() =
        runTest {
            val viewModel = RegistrationViewModel(FakeRegistrationRepository(shouldFail = true))
            val effectDeferred = async { viewModel.effects.first() }

            viewModel.register("mail@test.com", "123456", "123456")
            advanceUntilIdle()

            val effect = effectDeferred.await()
            assertTrue(effect is RegistrationUiEffect.ShowMessage)
        }

    @Test
    fun backToSignIn_emitsNavigateBack() =
        runTest {
            val viewModel = RegistrationViewModel(FakeRegistrationRepository())
            val effectDeferred = async { viewModel.effects.first() }

            viewModel.backToSignIn()
            advanceUntilIdle()

            assertEquals(RegistrationUiEffect.NavigateBack, effectDeferred.await())
        }

    private class FakeRegistrationRepository(
        private val shouldFail: Boolean = false,
    ) : RegistrationRepository {
        override suspend fun register(
            email: String,
            password: String,
        ): String {
            if (shouldFail) throw IllegalStateException("boom")
            return "user-1"
        }

        override suspend fun getRandomAvatarUrl(): String = "https://example.com/avatar.jpg"

        override suspend fun createUserImageRecord(
            userId: String,
            imageUrl: String,
        ) = Unit
    }
}
