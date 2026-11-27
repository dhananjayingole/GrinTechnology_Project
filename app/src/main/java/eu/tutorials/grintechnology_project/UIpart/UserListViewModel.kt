package eu.tutorials.grintechnology_project.UIpart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import eu.tutorials.grintechnology_project.data.model.User
import eu.tutorials.grintechnology_project.data.remote.RetrofitClient
import eu.tutorials.grintechnology_project.data.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserListUiState(
    val users: List<User> = emptyList(),
    val isInitialLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,          // full-screen error (nothing loaded yet)
    val loadMoreError: String? = null,  // footer error (next page failed)
    val endReached: Boolean = false
)

class UserListViewModel(private val repository: UserRepository) : ViewModel() {

    private val _state = MutableStateFlow(UserListUiState(isInitialLoading = true))
    val state: StateFlow<UserListUiState> = _state.asStateFlow()

    // One-shot messages (snackbar)
    private val _events = Channel<String>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var currentPage = 0
    private var job: Job? = null

    init {
        loadNextPage()
    }

    fun loadNextPage() {
        if (job?.isActive == true || _state.value.endReached) return

        job = viewModelScope.launch {
            _state.update {
                it.copy(
                    isInitialLoading = it.users.isEmpty(),
                    isLoadingMore = it.users.isNotEmpty(),
                    error = null,
                    loadMoreError = null
                )
            }

            repository.getUsers(currentPage + 1)
                .onSuccess { response ->
                    currentPage = response.page
                    _state.update {
                        it.copy(
                            users = it.users + response.data,
                            isInitialLoading = false,
                            isLoadingMore = false,
                            endReached = response.page >= response.totalPages
                        )
                    }
                }
                .onFailure { e ->
                    val message = e.message ?: "Something went wrong"
                    _state.update {
                        if (it.users.isEmpty()) {
                            it.copy(isInitialLoading = false, isLoadingMore = false, error = message)
                        } else {
                            it.copy(isLoadingMore = false, loadMoreError = message)
                        }
                    }
                }
        }
    }

    fun refresh() {
        job?.cancel()
        job = viewModelScope.launch {
            _state.update {
                it.copy(isRefreshing = true, isLoadingMore = false, loadMoreError = null)
            }

            repository.getUsers(1)
                .onSuccess { response ->
                    currentPage = response.page
                    _state.update {
                        it.copy(
                            users = response.data,   // replace list with fresh page 1
                            isRefreshing = false,
                            isInitialLoading = false,
                            error = null,
                            endReached = response.page >= response.totalPages
                        )
                    }
                }
                .onFailure { e ->
                    val message = e.message ?: "Refresh failed"
                    _state.update {
                        it.copy(
                            isRefreshing = false,
                            error = if (it.users.isEmpty()) message else null
                        )
                    }
                    _events.trySend(message)
                }
        }
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                UserListViewModel(UserRepository(RetrofitClient.api)) as T
        }
    }
}