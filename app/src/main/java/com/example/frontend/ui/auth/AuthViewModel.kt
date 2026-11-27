package com.example.sewanada.ui.auth

import androidx.lifecycle.viewModelScope
import com.example.sewanada.data.remote.ServiceLocator
import com.example.sewanada.ui.common.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val loading = MutableStateFlow(false)

    /** Jika berhasil, token tersimpan di DataStore dan sesi berubah -> UI pindah otomatis. */
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) { message.value = "Email dan sandi wajib diisi"; return }
        viewModelScope.launch {
            loading.value = true
            repo.login(email.trim(), password).onFailure { message.value = it.message }
            loading.value = false
        }
    }

    fun register(
        name: String, email: String, password: String, confirm: String,
        phone: String, role: String, shop: String, onSuccess: () -> Unit
    ) {
        when {
            name.isBlank() || email.isBlank() || password.isBlank() -> message.value = "Nama, email, dan sandi wajib diisi"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> message.value = "Format email tidak valid"
            password.length < 8 -> message.value = "Sandi minimal 8 karakter"
            password != confirm -> message.value = "Konfirmasi sandi tidak sama"
            role == "owner" && shop.isBlank() -> message.value = "Nama toko wajib diisi untuk pemilik"
            else -> viewModelScope.launch {
                loading.value = true
                repo.register(name.trim(), email.trim(), password, phone.trim(), role, shop.trim())
                    .onSuccess { message.value = "Registrasi berhasil, silakan login"; onSuccess() }
                    .onFailure { message.value = it.message }
                loading.value = false
            }
        }
    }
}
