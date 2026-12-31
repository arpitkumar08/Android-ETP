package com.example.etp.fintech

import java.math.BigDecimal

data class AccountDetails(
    val accountId: String,
    val ownerName: String,
    val balance: BigDecimal,
    val isFrozen: Boolean = false
)

interface AccountRepository {
    suspend fun fetchAccountDetails(accountId: String): AccountDetails
}
