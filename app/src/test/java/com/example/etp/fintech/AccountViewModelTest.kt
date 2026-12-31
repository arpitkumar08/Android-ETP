package com.example.etp.fintech

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class AccountViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var accountRepository: AccountRepository
    private lateinit var viewModel: AccountViewModel
//  wrritng for the new branch
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        accountRepository = mockk()
        viewModel = AccountViewModel(accountRepository, testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadAccountDetails throws exception updates state flow through Loading to Error`() = runTest(testDispatcher) {
        val accountId = "FIN-ACC-1002"
        val exceptionMessage = "Secure handshake timeout"
        coEvery { accountRepository.fetchAccountDetails(accountId) } throws RuntimeException(exceptionMessage)

        viewModel.loadAccountDetails(accountId)
        testDispatcher.scheduler.advanceUntilIdle()

        val currentState = viewModel.uiState.value
        assertTrue(currentState is AccountUiState.Error)
        assertEquals(exceptionMessage, (currentState as AccountUiState.Error).message)
        assertEquals("FINTECH_ERR_NETWORK_EXCEPTION", currentState.errorCode)

        coVerify(exactly = 1) { accountRepository.fetchAccountDetails(accountId) }
    }
}
