package com.example.splitease

import com.example.splitease.data.Currency
import com.example.splitease.data.Expense
import com.example.splitease.data.ExpenseCategory
import com.example.splitease.data.ExpenseDao
import com.example.splitease.data.ExpenseRepository
import com.example.splitease.data.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeExpenseDao : ExpenseDao {
    private val items = mutableListOf<Expense>()
    private val flow = MutableStateFlow<List<Expense>>(emptyList())

    override fun observeAll(): Flow<List<Expense>> = flow

    override suspend fun insert(expense: Expense): Long {
        val newId = (items.maxOfOrNull { it.id } ?: 0L) + 1L
        val saved = if (expense.id == 0L) expense.copy(id = newId) else expense
        items.removeAll { it.id == saved.id }
        items.add(saved)
        flow.value = items.toList()
        return saved.id
    }

    override suspend fun update(expense: Expense) {
        items.removeAll { it.id == expense.id }
        items.add(expense)
        flow.value = items.toList()
    }

    override suspend fun delete(expense: Expense) {
        items.removeAll { it.id == expense.id }
        flow.value = items.toList()
    }
}

private class FakeUserPreferencesRepository : UserPreferencesRepository {
    private val _monthlyLimitMinor = MutableStateFlow(50000L)
    override val monthlyLimitMinor: StateFlow<Long> = _monthlyLimitMinor

    private val _selectedCurrency = MutableStateFlow(Currency.USD)
    override val selectedCurrency: StateFlow<Currency> = _selectedCurrency

    override fun setMonthlyLimit(limitMinor: Long) {
        _monthlyLimitMinor.value = limitMinor
    }

    override fun setCurrency(currency: Currency) {
        _selectedCurrency.value = currency
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var dao: FakeExpenseDao
    private lateinit var repository: ExpenseRepository
    private lateinit var prefsRepository: FakeUserPreferencesRepository
    private lateinit var viewModel: ExpenseViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        dao = FakeExpenseDao()
        repository = ExpenseRepository(dao)
        prefsRepository = FakeUserPreferencesRepository()
        viewModel = ExpenseViewModel(repository, prefsRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addExpense_addsItemToFlow() = runTest {
        backgroundScope.launch { viewModel.expenses.collect {} }

        viewModel.addExpense("Groceries", 4500L, ExpenseCategory.FOOD)
        testDispatcher.scheduler.advanceUntilIdle()

        val list = viewModel.expenses.value
        assertEquals(1, list.size)
        assertEquals("Groceries", list[0].title)
        assertEquals(4500L, list[0].amountMinor)
    }

    @Test
    fun deleteExpense_removesItemAndUndoRestoresIt() = runTest {
        backgroundScope.launch { viewModel.expenses.collect {} }

        viewModel.addExpense("Lunch", 1200L, ExpenseCategory.FOOD)
        testDispatcher.scheduler.advanceUntilIdle()

        val item = viewModel.expenses.value[0]
        viewModel.deleteExpense(item)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.expenses.value.isEmpty())

        viewModel.undoDeleteExpense()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.expenses.value.size)
        assertEquals("Lunch", viewModel.expenses.value[0].title)
    }

    @Test
    fun updateMonthlyLimit_updatesStateFlow() = runTest {
        viewModel.updateMonthlyLimit(75000L)
        assertEquals(75000L, viewModel.monthlyLimitMinor.value)
    }

    @Test
    fun setCurrency_updatesStateFlow() = runTest {
        viewModel.setCurrency(Currency.EUR)
        assertEquals(Currency.EUR, viewModel.selectedCurrency.value)
    }
}
