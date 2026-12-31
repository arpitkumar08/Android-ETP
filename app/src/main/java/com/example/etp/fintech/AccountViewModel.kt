package com.example.etp.fintech

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AccountUiState {
    data object Idle : AccountUiState
    data object Loading : AccountUiState
    data class Success(val accountDetails: AccountDetails) : AccountUiState
    data class Error(val message: String, val errorCode: String? = null) : AccountUiState
}

class AccountViewModel(
    private val accountRepository: AccountRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow<AccountUiState>(AccountUiState.Idle)
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    fun loadAccountDetails(accountId: String) {
        viewModelScope.launch(dispatcher) {
            _uiState.value = AccountUiState.Loading
            try {
                val details = accountRepository.fetchAccountDetails(accountId)
                if (details.isFrozen) {
                    _uiState.value = AccountUiState.Error(
                        message = "Account is frozen due to regulatory compliance or security hold.",
                        errorCode = "FINTECH_ERR_ACCOUNT_FROZEN"
                    )
                } else {
                    _uiState.value = AccountUiState.Success(details)
                }
            } catch (e: Exception) {
                _uiState.value = AccountUiState.Error(
                    message = e.localizedMessage ?: "Failed to retrieve secure account details.",
                    errorCode = "FINTECH_ERR_NETWORK_EXCEPTION"
                )
            }
        }
    }
}
