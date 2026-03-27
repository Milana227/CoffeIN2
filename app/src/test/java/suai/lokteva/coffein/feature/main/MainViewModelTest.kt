package suai.lokteva.coffein.feature.main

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
import suai.lokteva.coffein.dataBaseTableClass.ParentItem
import suai.lokteva.coffein.dataBaseTableClass.Promotion
import suai.lokteva.coffein.domain.main.MainRepository

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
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
    fun loadInitialData_success_updatesState_andLoadsCategories() =
        runTest {
            val promotions =
                listOf(
                    Promotion(1, "promo1", "short1", "desc1", "image1"),
                    Promotion(2, "promo2", "short2", "desc2", "image2"),
                )
            val categories = listOf(ParentItem(1, "coffee"))
            val repository =
                FakeMainRepository(
                    promotions = promotions,
                    categories = categories,
                    userId = "user-1",
                )
            val viewModel = MainViewModel(repository)

            viewModel.loadInitialData()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(promotions, state.promotions)
            assertEquals(categories, state.categories)
            assertEquals(0, state.selectedPromotionIndex)
            assertFalse(state.isLoading)
            assertEquals(1, repository.loadPromotionsCalls)
            assertEquals(1, repository.loadCategoriesCalls)
        }

    @Test
    fun loadInitialData_failure_emitsErrorEffect() =
        runTest {
            val repository = FakeMainRepository(shouldThrowOnPromotions = true)
            val viewModel = MainViewModel(repository)

            val effectDeferred = async { viewModel.effects.first() }

            viewModel.loadInitialData()
            advanceUntilIdle()

            val effect = effectDeferred.await()
            assertEquals(
                MainUiEffect.ShowMessage("Ошибка загрузки данных: promotions failed"),
                effect,
            )
        }

    @Test
    fun onPromotionSwitchRequested_rotatesSelectedIndex() =
        runTest {
            val promotions =
                listOf(
                    Promotion(1, "promo1", "short1", "desc1", "image1"),
                    Promotion(2, "promo2", "short2", "desc2", "image2"),
                )
            val repository = FakeMainRepository(promotions = promotions, userId = null)
            val viewModel = MainViewModel(repository)

            viewModel.loadInitialData()
            advanceUntilIdle()

            viewModel.onPromotionSwitchRequested()
            viewModel.onPromotionSwitchRequested()

            val state = viewModel.uiState.value
            assertEquals(0, state.selectedPromotionIndex)
        }

    @Test
    fun loadInitialData_whenUserIdIsNull_doesNotLoadCategories() =
        runTest {
            val repository =
                FakeMainRepository(
                    promotions = listOf(Promotion(1, "promo1", "short1", "desc1", "image1")),
                    categories = listOf(ParentItem(1, "coffee")),
                    userId = null,
                )
            val viewModel = MainViewModel(repository)

            viewModel.loadInitialData()
            advanceUntilIdle()

            assertEquals(1, repository.loadPromotionsCalls)
            assertEquals(0, repository.loadCategoriesCalls)
            assertTrue(viewModel.uiState.value.categories.isEmpty())
        }

    @Test
    fun loadInitialData_calledTwice_executesOnlyOnce() =
        runTest {
            val repository =
                FakeMainRepository(
                    promotions = listOf(Promotion(1, "promo1", "short1", "desc1", "image1")),
                    userId = null,
                )
            val viewModel = MainViewModel(repository)

            viewModel.loadInitialData()
            viewModel.loadInitialData()
            advanceUntilIdle()

            assertEquals(1, repository.loadPromotionsCalls)
        }

    private class FakeMainRepository(
        private val promotions: List<Promotion> = emptyList(),
        private val categories: List<ParentItem> = emptyList(),
        private val userId: String? = null,
        private val shouldThrowOnPromotions: Boolean = false,
    ) : MainRepository {
        var loadPromotionsCalls = 0
        var loadCategoriesCalls = 0

        override suspend fun loadPromotions(): List<Promotion> {
            loadPromotionsCalls++
            if (shouldThrowOnPromotions) {
                throw IllegalStateException("promotions failed")
            }
            return promotions
        }

        override suspend fun loadCategories(userId: String): List<ParentItem> {
            loadCategoriesCalls++
            return categories
        }

        override fun currentUserId(): String? = userId
    }
}
