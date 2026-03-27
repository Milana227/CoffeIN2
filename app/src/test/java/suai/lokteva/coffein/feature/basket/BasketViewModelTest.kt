package suai.lokteva.coffein.feature.basket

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
import suai.lokteva.coffein.dataBaseTableClass.Product
import suai.lokteva.coffein.domain.basket.BasketRepository

@OptIn(ExperimentalCoroutinesApi::class)
class BasketViewModelTest {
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
    fun loadBasket_success_updatesItemsAndTotal() =
        runTest {
            val products =
                mutableListOf(
                    Product(1, "Latte", Price = 10.0, Category = 1, image = "img", amount = 2),
                    Product(2, "Mocha", Price = 7.0, Category = 1, image = "img", amount = 1),
                )
            val repository = FakeBasketRepository(products)
            val viewModel = BasketViewModel(repository)

            viewModel.loadBasket()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(2, state.items.size)
            assertEquals(27.0, state.totalPrice, 0.01)
            assertFalse(state.isLoading)
        }

    @Test
    fun onDeleteItem_removesProductAndCallsRepository() =
        runTest {
            val repository =
                FakeBasketRepository(
                    mutableListOf(Product(1, "Latte", Price = 10.0, Category = 1, image = "img")),
                )
            val viewModel = BasketViewModel(repository)
            viewModel.loadBasket()
            advanceUntilIdle()

            viewModel.onDeleteItem(1)
            advanceUntilIdle()

            assertTrue(repository.deletedProductIds.contains(1))
            assertTrue(viewModel.uiState.value.items.isEmpty())
        }

    @Test
    fun placeOrder_withEmptyBasket_emitsValidationMessage() =
        runTest {
            val viewModel = BasketViewModel(FakeBasketRepository())
            val effectDeferred = async { viewModel.effects.first() }

            viewModel.placeOrder()
            advanceUntilIdle()

            assertEquals(
                BasketUiEffect.ShowMessage("Невозможно оформить заказ. Корзина пуста"),
                effectDeferred.await(),
            )
        }

    @Test
    fun placeOrder_success_emitsCheckoutAndCompleted_andClearsState() =
        runTest {
            val products =
                mutableListOf(
                    Product(1, "Latte", Price = 10.0, Category = 1, image = "img", amount = 2),
                )
            val repository = FakeBasketRepository(products)
            val viewModel = BasketViewModel(repository)
            viewModel.loadBasket()
            advanceUntilIdle()

            val effects = mutableListOf<BasketUiEffect>()
            val collectJob = async { viewModel.effects.take(2).toList(effects) }

            viewModel.placeOrder()
            advanceUntilIdle()
            collectJob.await()

            assertEquals(1, repository.createdOrders)
            assertEquals(listOf(1), repository.clearedProductIds)
            assertTrue(viewModel.uiState.value.items.isEmpty())
            assertEquals(BasketUiEffect.OrderCompleted, effects[1])
        }

    private class FakeBasketRepository(
        private val products: MutableList<Product> = mutableListOf(),
        private val shouldThrowOnLoad: Boolean = false,
    ) : BasketRepository {
        val deletedProductIds = mutableListOf<Int>()
        var clearedProductIds: List<Int> = emptyList()
        var createdOrders = 0

        override suspend fun loadBasketProducts(): List<Product> {
            if (shouldThrowOnLoad) throw IllegalStateException("load failed")
            return products
        }

        override suspend fun removeBasketItem(productId: Int) {
            deletedProductIds.add(productId)
            products.removeAll { it.id_product == productId }
        }

        override suspend fun createOrder(items: List<Product>) {
            createdOrders++
        }

        override suspend fun clearBasket(productIds: List<Int>) {
            clearedProductIds = productIds
            products.removeAll { it.id_product in productIds }
        }

        override fun currentUserId(): String? = "user-1"
    }
}
