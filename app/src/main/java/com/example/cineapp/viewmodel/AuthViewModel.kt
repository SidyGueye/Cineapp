package com.example.cineapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineapp.data.SupabaseClient
import com.example.cineapp.data.SupabaseClient.supabase
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.gotrue.providers.builtin.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage
    val currentUser
        get() = SupabaseClient.supabase.gotrue.currentUserOrNull()



    init {
        checkSession()
    }

    fun checkSession() {
        viewModelScope.launch {
            val session = supabase.gotrue.currentSessionOrNull()
            _isAuthenticated.value = session != null
        }
    }

    fun login(email: String, password: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                supabase.gotrue.loginWith(Email) {
                    this.email = email
                    this.password = password
                }

                val session = supabase.gotrue.currentSessionOrNull()
                _isAuthenticated.value = session != null
                _loginSuccess.value = session != null
                _errorMessage.value = null

                if (session != null) {
                    onSuccess?.invoke()
                }

            } catch (e: Exception) {
                _errorMessage.value = "Erreur de connexion : ${e.message}"
            }
        }
    }

    fun register(email: String, password: String, onSuccess: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                supabase.gotrue.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }

                _errorMessage.value = null
                onSuccess?.invoke()

            } catch (e: Exception) {
                _errorMessage.value = "Erreur d'inscription : ${e.message}"
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                supabase.gotrue.logout()
                _isAuthenticated.value = false
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors de la déconnexion : ${e.message}"
            }
        }
    }

    fun resetLoginSuccess() {
        _loginSuccess.value = false
    }
    fun getUserId(): String? {
        return supabase.gotrue.currentUserOrNull()?.id
    }


}
