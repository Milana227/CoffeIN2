package suai.lokteva.coffein.feature.menu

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
import suai.lokteva.coffein.dataBaseTableClass.CategoryItem
import suai.lokteva.coffein.dataBaseTableClass.Product
import suai.lokteva.coffein.domain.menu.MenuRepository

@OptIn(ExperimentalCoroutinesApi::class)
class MenuWaveViewModelsTest {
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
    fun menuViewModel_loadCategories_success_updatesState() {
        runTest {
            val categories = listOf(CategoryItem(1, "Coffee", null))
            val repository = FakeMenuRepository(categories = categories)
            val viewModel = MenuViewModel(repository)

            viewModel.loadCategories()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(categories, state.categories)
            assertFalse(state.isSearchMode)
            assertFalse(state.isLoading)
        }
    }

    @Test
    fun menuViewModel_searchProducts_withNoUserId_keepsFavoriteFalse() {
        runTest {
            val products = listOf(Product(1, "Latte", Price = 10.0, Category = 1, image = "img"))
            val repository = FakeMenuRepository(searchProducts = products, userId = null)
            val viewModel = MenuViewModel(repository)

            viewModel.searchProducts("lat")
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.isSearchMode)
            assertEquals(1, state.products.size)
            assertFalse(state.products.first().favorite)
        }
    }

    @Test
    fun categoryMenuViewModel_error_emitsMessage() {
        runTest {
            val repository = FakeMenuRepository(shouldThrowOnCategoryLoad = true)
            val viewModel = CategoryMenuViewModel(repository)

            val effectDeferred = async { viewModel.effects.first() }
            viewModel.loadProducts("1")
            advanceUntilIdle()

            assertEquals(
                CategoryMenuUiEffect.ShowMessage("Ошибка загрузки данных: category failed"),
                effectDeferred.await(),
            )
        }
    }

    @Test
    fun favoriteViewModel_loadFavorites_success_updatesState() {
        runTest {
            val favorites = listOf(Product(2, "Mocha", Price = 12.0, Category = 1, image = "img"))
            val repository = FakeMenuRepository(favoriteProducts = favorites)
            val viewModel = FavoriteViewModel(repository)

            viewModel.loadFavorites()
            advanceUntilIdle()

            assertEquals(favorites, viewModel.uiState.value.products)
        }
    }

    private class FakeMenuRepository(
        private val categories: List<CategoryItem> = emptyList(),
        private val searchProducts: List<Product> = emptyList(),
        private val categoryProducts: List<Product> = emptyList(),
        private val favoriteProducts: List<Product> = emptyList(),
        private val userId: String? = "user-1",
        private val shouldThrowOnCategoryLoad: Boolean = false,
    ) : MenuRepository {
        override suspend fun loadCategories(): List<CategoryItem> = categories

        override suspend fun searchProducts(query: String): List<Product> {
            if (userId == null) {
                searchProducts.forEach { it.favorite = false }
            }
            return searchProducts
        }

        override suspend fun loadProductsByCategory(categoryId: String): List<Product> {
            if (shouldThrowOnCategoryLoad) {
                throw IllegalStateException("category failed")
            }
            return categoryProducts
        }

        override suspend fun loadFavoriteProducts(): List<Product> = favoriteProducts

        override fun currentUserId(): String? = userId
    }
}
