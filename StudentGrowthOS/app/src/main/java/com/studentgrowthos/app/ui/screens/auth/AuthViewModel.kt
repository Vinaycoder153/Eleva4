package com.studentgrowthos.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.studentgrowthos.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<FirebaseUser?> = authRepository.currentUser

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String, onSuccess: () -> Unit) {
        _uiState.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            authRepository.signInWithEmail(email, password)
                .onSuccess {
                    _uiState.value = AuthUiState(isLoading = false)
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.value = AuthUiState(isLoading = false, errorMessage = e.message ?: "Sign in failed")
                }
        }
    }

    fun signUp(name: String, email: String, password: String, onSuccess: () -> Unit) {
        _uiState.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            authRepository.signUpWithEmail(email, password, name)
                .onSuccess {
                    _uiState.value = AuthUiState(isLoading = false)
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.value = AuthUiState(isLoading = false, errorMessage = e.message ?: "Sign up failed")
                }
        }
    }

    fun signInWithGoogle(idToken: String, onSuccess: () -> Unit) {
        _uiState.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            authRepository.signInWithGoogle(idToken)
                .onSuccess {
                    _uiState.value = AuthUiState(isLoading = false)
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.value = AuthUiState(isLoading = false, errorMessage = e.message ?: "Google sign-in failed")
                }
        }
    }

    fun clearError() { _uiState.value = _uiState.value.copy(errorMessage = null) }

    fun signOut() {
        authRepository.signOut()
    }
}
