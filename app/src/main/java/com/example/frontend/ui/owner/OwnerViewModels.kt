package com.example.sewanada.ui.owner

import androidx.lifecycle.viewModelScope
import com.example.sewanada.data.model.Category
import com.example.sewanada.data.model.Instrument
import com.example.sewanada.data.remote.ServiceLocator
import com.example.sewanada.ui.common.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/** Daftar alat milik owner + hapus. */
class OwnerItemsViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val items = MutableStateFlow<List<Instrument>>(emptyList())
    val loading = MutableStateFlow(true)
    val error = MutableStateFlow<String?>(null)

    fun load() {
        viewModelScope.launch {
            loading.value = true; error.value = null
            repo.myInstruments().onSuccess { items.value = it }.onFailure { error.value = it.message }
            loading.value = false
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.deleteInstrument(id)
                .onSuccess { message.value = "Alat dihapus"; load() }
                .onFailure { message.value = it.message }
        }
    }
}

/** Form tambah / ubah alat (id = 0 berarti alat baru). */
class ItemFormViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val categories = MutableStateFlow<List<Category>>(emptyList())
    val item = MutableStateFlow<Instrument?>(null)
    val saving = MutableStateFlow(false)
    val ready = MutableStateFlow(false)

    fun load(id: Int) {
        viewModelScope.launch {
            repo.categories().onSuccess { categories.value = it }.onFailure { message.value = it.message }
            if (id != 0) repo.instrument(id).onSuccess { item.value = it }.onFailure { message.value = it.message }
            ready.value = true
        }
    }

    fun save(
        id: Int, name: String, brand: String, categoryId: Int?, price: String, stock: String,
        condition: String, desc: String, photo: ByteArray?, onSuccess: () -> Unit
    ) {
        when {
            name.isBlank() -> message.value = "Nama alat wajib diisi"
            categoryId == null -> message.value = "Pilih kategori"
            (price.toDoubleOrNull() ?: 0.0) <= 0.0 -> message.value = "Harga harus lebih dari 0"
            (stock.toIntOrNull() ?: 0) < 1 -> message.value = "Stok minimal 1"
            else -> viewModelScope.launch {
                saving.value = true
                repo.saveInstrument(if (id == 0) null else id, name.trim(), brand.trim(), categoryId, price, stock, condition, desc.trim(), photo)
                    .onSuccess { message.value = "Alat disimpan"; onSuccess() }
                    .onFailure { message.value = it.message }
                saving.value = false
            }
        }
    }
}
