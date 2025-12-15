package com.sajjathossansumon.travelnest.view.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.sajjathossansumon.travelnest.data.repository.AuthRepository
import com.sajjathossansumon.travelnest.data.core.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _signupState =
        MutableStateFlow<Resource<FirebaseUser>>(Resource.Idle as Resource<FirebaseUser>)
    val signupState: StateFlow<Resource<FirebaseUser>> = _signupState

    private val _loginState =
        MutableStateFlow<Resource<FirebaseUser>>(Resource.Idle as Resource<FirebaseUser>)
    val loginState: StateFlow<Resource<FirebaseUser>> = _loginState


    private val _logoutState =
        MutableStateFlow<Resource<String>>(Resource.Idle as Resource<String>)
    val logoutState: StateFlow<Resource<String>> = _logoutState

    fun register(email: String, password: String, confirmPassword: String, userName: String) {
        if (password != confirmPassword) {
            _signupState.value = Resource.Error("Passwords do not match.")
            return
        }
        if (email.isBlank() || password.isBlank() || userName.isBlank()) {
            _signupState.value = Resource.Error("All fields must be filled.")
            return
        }

        viewModelScope.launch {
            _signupState.value = Resource.Loading()
            _signupState.value = repository.registerUser(email, password, userName)
        }
    }


    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = Resource.Error("Email and password cannot be empty.")
            return
        }

        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            _loginState.value = repository.loginUser(email, password)
        }
    }

    fun checkAutoLogin(): Boolean {
        return repository.getCurrentUser() != null
    }

    fun logout() {
        viewModelScope.launch {
            _logoutState.value = Resource.Loading()
            _logoutState.value = repository.logoutUser()
        }
    }
    fun getCurrentUser() = repository.getCurrentUser()
}