package suai.lokteva.coffein.feature.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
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
import suai.lokteva.coffein.domain.auth.AuthRepository
import suai.lokteva.coffein.domain.auth.CredentialsStore
import suai.lokteva.coffein.domain.auth.SavedCredentials

@OptIn(ExperimentalCoroutinesApi::class)
class AuthorizationViewModelTest {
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
    fun signIn_success_emitsWelcomeAndNavigate_andSavesCredentialsWhenRememberEnabled() =
        runTest {
            val authRepository = FakeAuthRepository()
            val credentialsStore = FakeCredentialsStore()
            val viewModel = AuthorizationViewModel(authRepository, credentialsStore)

            viewModel.updateRemember(true)

            val effects = mutableListOf<AuthorizationEffect>()
            val collectJob =
                async {
                    viewModel.effects.take(2).toList(effects)
                }

            viewModel.signIn("user@test.dev", "qwerty")
            advanceUntilIdle()
            collectJob.await()

            assertTrue(authRepository.signInCalled)
            assertEquals("user@test.dev", authRepository.lastEmail)
            assertEquals("qwerty", authRepository.lastPassword)
            assertTrue(credentialsStore.saveCalled)
            assertFalse(credentialsStore.clearCalled)
            assertEquals(
                AuthorizationEffect.ShowMessage("Добро пожаловать"),
                effects[0],
            )
            assertEquals(
                AuthorizationEffect.NavigateToMain(isAnonymous = false),
                effects[1],
            )
        }

    @Test
    fun signIn_blankFields_emitsValidationMessage_andDoesNotCallRepository() =
        runTest {
            val authRepository = FakeAuthRepository()
            val viewModel = AuthorizationViewModel(authRepository, FakeCredentialsStore())

            val effectDeferred = async { viewModel.effects.first() }

            viewModel.signIn("", "")
            advanceUntilIdle()

            val effect = effectDeferred.await()
            assertEquals(
                AuthorizationEffect.ShowMessage("Заполните email и пароль"),
                effect,
            )
            assertFalse(authRepository.signInCalled)
        }

    @Test
    fun signIn_success_clearsCredentialsWhenRememberDisabled() =
        runTest {
            val authRepository = FakeAuthRepository()
            val credentialsStore = FakeCredentialsStore()
            val viewModel = AuthorizationViewModel(authRepository, credentialsStore)

            viewModel.updateRemember(false)
            val effects = mutableListOf<AuthorizationEffect>()
            val collectJob =
                async {
                    viewModel.effects.take(2).toList(effects)
                }

            viewModel.signIn("user@test.dev", "qwerty")
            advanceUntilIdle()
            collectJob.await()

            assertTrue(authRepository.signInCalled)
            assertFalse(credentialsStore.saveCalled)
            assertTrue(credentialsStore.clearCalled)
            assertEquals(AuthorizationEffect.NavigateToMain(isAnonymous = false), effects[1])
        }

    @Test
    fun signIn_failure_emitsMappedErrorMessage() =
        runTest {
            val authRepository = FakeAuthRepository(shouldThrowOnSignIn = true)
            val viewModel = AuthorizationViewModel(authRepository, FakeCredentialsStore())

            val effectDeferred = async { viewModel.effects.first() }
            viewModel.signIn("user@test.dev", "qwerty")
            advanceUntilIdle()

            assertEquals(
                AuthorizationEffect.ShowMessage("Ошибка при входе: sign in failed"),
                effectDeferred.await(),
            )
        }

    @Test
    fun signInAnonymously_success_emitsMessageAndNavigation() =
        runTest {
            val authRepository = FakeAuthRepository()
            val viewModel = AuthorizationViewModel(authRepository, FakeCredentialsStore())

            val effects = mutableListOf<AuthorizationEffect>()
            val collectJob =
                async {
                    viewModel.effects.take(2).toList(effects)
                }

            viewModel.signInAnonymously()
            advanceUntilIdle()
            collectJob.await()

            assertTrue(authRepository.signInAnonymousCalled)
            assertEquals(
                AuthorizationEffect.ShowMessage("Вы вошли как анонимный пользователь"),
                effects[0],
            )
            assertEquals(AuthorizationEffect.NavigateToMain(isAnonymous = true), effects[1])
        }

    @Test
    fun signInAnonymously_failure_emitsMappedErrorMessage() =
        runTest {
            val authRepository = FakeAuthRepository(shouldThrowOnAnonymous = true)
            val viewModel = AuthorizationViewModel(authRepository, FakeCredentialsStore())

            val effectDeferred = async { viewModel.effects.first() }
            viewModel.signInAnonymously()
            advanceUntilIdle()

            assertEquals(
                AuthorizationEffect.ShowMessage("Ошибка анонимного входа: anonymous failed"),
                effectDeferred.await(),
            )
        }

    private class FakeAuthRepository(
        private val shouldThrowOnSignIn: Boolean = false,
        private val shouldThrowOnAnonymous: Boolean = false,
    ) : AuthRepository {
        var signInCalled = false
        var signInAnonymousCalled = false
        var lastEmail: String? = null
        var lastPassword: String? = null

        override suspend fun signIn(
            email: String,
            password: String,
        ) {
            if (shouldThrowOnSignIn) {
                throw IllegalStateException("sign in failed")
            }
            signInCalled = true
            lastEmail = email
            lastPassword = password
        }

        override suspend fun signInAnonymously() {
            if (shouldThrowOnAnonymous) {
                throw IllegalStateException("anonymous failed")
            }
            signInAnonymousCalled = true
        }
    }

    private class FakeCredentialsStore(
        private var saved: SavedCredentials = SavedCredentials("", "", false),
    ) : CredentialsStore {
        var saveCalled = false
        var clearCalled = false

        override fun load(): SavedCredentials = saved

        override fun save(
            email: String,
            password: String,
            remember: Boolean,
        ) {
            saveCalled = true
            saved = SavedCredentials(email, password, remember)
        }

        override fun clear() {
            clearCalled = true
            saved = SavedCredentials("", "", false)
        }
    }
}
