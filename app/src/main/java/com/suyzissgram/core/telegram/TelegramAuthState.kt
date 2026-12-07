package com.suyzissgram.core.telegram

sealed interface TelegramAuthState {
    data object WaitingForTdLibParameters : TelegramAuthState
    data object WaitingForPhoneNumber : TelegramAuthState
    data object WaitingForCode : TelegramAuthState
    data object WaitingForPassword : TelegramAuthState
    data object Ready : TelegramAuthState
    data class Error(val message: String) : TelegramAuthState
}
