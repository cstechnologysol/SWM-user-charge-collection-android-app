package com.pos.feesdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pos.data.network.Result
import com.pos.data.repository.Repository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerDetailsViewModel @Inject constructor(
    private val repository: Repository
) : ViewModel() {

    private val _fetchEnuDetailsUiState = MutableStateFlow(CustomerDetailsUIState())
    val fetchEnuDetailsState: StateFlow<CustomerDetailsUIState> =
        _fetchEnuDetailsUiState.asStateFlow()

    internal fun fetchEnuDetails(enumNo: String) = viewModelScope.launch {
        _fetchEnuDetailsUiState.value = CustomerDetailsUIState(loading = true)
        repository.fetchEnuDetails(enumNo).collectLatest { result ->
            when (result) {
                is Result.Failure -> {
                    _fetchEnuDetailsUiState.value = CustomerDetailsUIState(failureResult = result)
                }

                is Result.Success -> {
                    _fetchEnuDetailsUiState.value =
                        CustomerDetailsUIState(success = true, value = result.value)
                }
            }
        }
    }
}