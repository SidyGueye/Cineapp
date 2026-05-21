package com.example.cineapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineapp.data.SupabaseClient
import com.example.cineapp.data.SupabaseClient.supabase
import com.example.cineapp.model.UserInfo
import io.github.jan.supabase.gotrue.gotrue
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch



class AuthViewModel : ViewModel() {

    public val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage
    val currentUser
        get() = SupabaseClient.supabase.gotrue.currentUserOrNull()

    private val _userInfo = MutableStateFlow<UserInfo?>(null)
    val userInfo: StateFlow<UserInfo?> = _userInfo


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
                _errorMessage.value = formatLoginError(e.message)
            }
        }
    }

    suspend fun fetchUserInfo(): UserInfo? {
        return try {
            val currentUserId = SupabaseClient.supabase.gotrue.currentUserOrNull()?.id ?: return null

            val allUsers = SupabaseClient.supabase.postgrest["utilisateurs"]
                .select()
                .decodeList<UserInfo>()

            allUsers.find { it.id == currentUserId }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    fun loadUserInfo() {
        viewModelScope.launch {
            val userId = supabase.gotrue.currentUserOrNull()?.id
            if (userId != null) {
                _userInfo.value = fetchUserInfo()
            }
        }
    }







    fun register(
        email: String,
        password: String,
        nom: String,
        prenom: String,

        telephone: String,
        onSuccess: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            try {
                supabase.gotrue.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }

                val userId = supabase.gotrue.currentUserOrNull()?.id
                if (userId != null) {
                    supabase.postgrest.from("utilisateurs").insert(
                        mapOf(
                            "id" to userId,
                            "nom" to nom,
                            "prenom" to prenom,
                            "email" to email,
                            "telephone" to telephone
                        )
                    )
                }

                _errorMessage.value = null
                onSuccess?.invoke()

            } catch (e: Exception) {
                _errorMessage.value = formatRegisterError(e.message)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                supabase.gotrue.logout()
                _isAuthenticated.value = false
                _userInfo.value = null
                _loginSuccess.value = false
                checkSession()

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

    private fun formatLoginError(message: String?): String {
        return when {
            message?.contains("invalid login credentials", true) == true ->
                "Email ou mot de passe incorrect."
            message?.contains("invalid email", true) == true ->
                "L'adresse email est invalide."
            message?.contains("password", true) == true ->
                "Mot de passe invalide ou manquant."
            else ->
                "Impossible de se connecter. Veuillez vérifier vos informations ou réessayer plus tard."
        }
    }
    private fun formatRegisterError(message: String?): String {
        return when {
            message == null -> "Une erreur inconnue est survenue."

            message.contains("User already registered", ignoreCase = true) ||
                    message.contains("duplicate key value", ignoreCase = true) ->
                "Un compte avec cet email existe déjà."

            message.contains("email", ignoreCase = true) &&
                    message.contains("not-null", ignoreCase = true) ->
                "L'adresse email est obligatoire."

            message.contains("password", ignoreCase = true) ->
                "Le mot de passe ne respecte pas les exigences."

            message.contains("violates row-level security", ignoreCase = true) ->
                "Permission refusée. Contactez l'administrateur."

            else ->
                "Erreur lors de l'inscription. Veuillez vérifier les champs et réessayer."
        }
    }


}
