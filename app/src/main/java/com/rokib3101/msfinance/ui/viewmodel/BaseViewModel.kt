package com.rokib3101.msfinance.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rokib3101.msfinance.data.repo.UserFacingException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/** Gives view models a one-shot message channel (shown as toasts) and safe error handling. */
abstract class BaseViewModel : ViewModel() {
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    protected fun post(message: String) {
        _messages.tryEmit(message)
    }

    /**
     * Runs [block]; problems the user can fix are shown as their own message, anything
     * unexpected as a generic one. [onSuccess] runs only if [block] completed.
     */
    protected fun launchSafely(onSuccess: (() -> Unit)? = null, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
                onSuccess?.invoke()
            } catch (e: UserFacingException) {
                post(e.message ?: "Something went wrong.")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                post("Something went wrong. Please try again.")
            }
        }
    }
}
