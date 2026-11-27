package com.example.sewanada.ui.admin

import androidx.lifecycle.viewModelScope
import com.example.sewanada.data.model.Category
import com.example.sewanada.data.model.User
import com.example.sewanada.data.remote.ServiceLocator
import com.example.sewanada.ui.common.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AdminCategoryViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val items = MutableStateFlow<List<Category>>(emptyList())
    val loading = MutableStateFlow(true)
    val search = MutableStateFlow("")

    fun load() {
        viewModelScope.launch {
            loading.value = true
            repo.categories(search.value).onSuccess { items.value = it }.onFailure { message.value = it.message }
            loading.value = false
        }
    }

    fun save(id: Int?, name: String, desc: String, onSuccess: () -> Unit) {
        if (name.isBlank()) { message.value = "Nama kategori wajib diisi"; return }
        viewModelScope.launch {
            repo.saveCategory(id, name.trim(), desc.trim())
                .onSuccess { message.value = "Kategori disimpan"; onSuccess(); load() }
                .onFailure { message.value = it.message }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.deleteCategory(id)
                .onSuccess { message.value = "Kategori dihapus"; load() }
                .onFailure { message.value = it.message }
        }
    }
}

class AdminUserViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val users = MutableStateFlow<List<User>>(emptyList())
    val loading = MutableStateFlow(true)
    val search = MutableStateFlow("")

    fun load() {
        viewModelScope.launch {
            loading.value = true
            repo.adminUsers(search.value).onSuccess { users.value = it }.onFailure { message.value = it.message }
            loading.value = false
        }
    }

    fun setRole(id: Int, role: String) {
        viewModelScope.launch {
            repo.setUserRole(id, role)
                .onSuccess { message.value = "Peran diperbarui"; load() }
                .onFailure { message.value = it.message }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.deleteUser(id)
                .onSuccess { message.value = "Pengguna dihapus"; load() }
                .onFailure { message.value = it.message }
        }
    }
}
