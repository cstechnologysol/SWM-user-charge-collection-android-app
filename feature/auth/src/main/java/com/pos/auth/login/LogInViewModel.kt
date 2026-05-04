package com.pos.auth.login

import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pos.data.network.Result
import com.pos.data.repository.Repository
import com.pos.utils.PrefKey
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogInViewModel @Inject constructor(
    private val repository: Repository,
    private val pref: SharedPreferences
) : ViewModel() {


    private val _loginUiState = MutableStateFlow(LoginUIState())
    val loginUiState: StateFlow<LoginUIState> = _loginUiState.asStateFlow()

    internal fun userLogin(username: String, password: String) = viewModelScope.launch {
        _loginUiState.value = LoginUIState(loading = true)
        repository.userLogin(username, password).collectLatest { result ->
            when (result) {
                is Result.Failure -> {
                    _loginUiState.value = LoginUIState(failureResult = result)
                }

                is Result.Success -> {
                    _loginUiState.value =
                        LoginUIState(success = true, value = result.value)
                }
            }
        }
    }

    internal fun saveUserId(userId: String) {
        pref.edit { putString(PrefKey.USER_ID, userId) }
    }
}