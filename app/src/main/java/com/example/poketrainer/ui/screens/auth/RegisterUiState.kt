package com.example.poketrainer.ui.screens.auth

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoading: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val regionError: String? = null,
    val passwordError: String? = null,
    val passwordConfirmationErorr: String? = null,
    val generalError: String? = null,
    val isRegisterSuccess: Boolean = false
)