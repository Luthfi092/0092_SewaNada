package com.example.sewanada.ui.renter

import androidx.lifecycle.viewModelScope
import com.example.sewanada.data.model.*
import com.example.sewanada.data.remote.ServiceLocator
import com.example.sewanada.ui.common.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Katalog: pencarian, filter kategori, dan filter ketersediaan tanggal. */
class CatalogViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val categories = MutableStateFlow<List<Category>>(emptyList())
    val items = MutableStateFlow<List<Instrument>>(emptyList())
    val loading = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)
    val search = MutableStateFlow("")
    val categoryId = MutableStateFlow<Int?>(null)
    val from = MutableStateFlow<String?>(null)
    val to = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch { repo.categories().onSuccess { categories.value = it } }
        load()
    }

    fun load() {
        viewModelScope.launch {
            loading.value = true; error.value = null
            // Filter tanggal hanya dipakai jika keduanya terisi
            val useDate = from.value != null && to.value != null
            repo.instruments(search.value, categoryId.value, if (useDate) from.value else null, if (useDate) to.value else null)
                .onSuccess { items.value = it }
                .onFailure { error.value = it.message }
            loading.value = false
        }
    }

    fun selectCategory(id: Int?) { categoryId.value = id; load() }
    fun setFrom(v: String?) { from.value = v; if (to.value != null || v == null) load() }
    fun setTo(v: String?) { to.value = v; if (from.value != null || v == null) load() }
    fun clearDates() { from.value = null; to.value = null; load() }
}

/** Detail alat + daftar review (ubah/hapus review milik sendiri). */
class DetailViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val item = MutableStateFlow<Instrument?>(null)
    val reviews = MutableStateFlow<List<Review>>(emptyList())
    val loading = MutableStateFlow(true)
    val error = MutableStateFlow<String?>(null)
    private var currentId = 0

    fun load(id: Int) {
        currentId = id
        viewModelScope.launch {
            loading.value = true; error.value = null
            repo.instrument(id).onSuccess { item.value = it }.onFailure { error.value = it.message }
            repo.reviews(id).onSuccess { reviews.value = it }
            loading.value = false
        }
    }

    fun updateReview(id: Int, rating: Int, comment: String) = viewModelScope.launch {
        repo.updateReview(id, rating, comment)
            .onSuccess { message.value = "Review diperbarui"; load(currentId) }
            .onFailure { message.value = it.message }
    }

    fun deleteReview(id: Int) = viewModelScope.launch {
        repo.deleteReview(id)
            .onSuccess { message.value = "Review dihapus"; load(currentId) }
            .onFailure { message.value = it.message }
    }
}

/** Form pemesanan sewa. */
class RentFormViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val item = MutableStateFlow<Instrument?>(null)
    val submitting = MutableStateFlow(false)

    fun load(id: Int) {
        viewModelScope.launch { repo.instrument(id).onSuccess { item.value = it }.onFailure { message.value = it.message } }
    }

    fun estimate(start: String?, end: String?, qty: Int): Pair<Int, Double>? {
        val p = item.value ?: return null
        if (start == null || end == null || qty < 1) return null
        val days = runCatching { ChronoUnit.DAYS.between(LocalDate.parse(start), LocalDate.parse(end)) + 1 }.getOrNull() ?: return null
        if (days < 1) return null
        return days.toInt() to days * qty * p.pricePerDay
    }

    fun submit(start: String?, end: String?, qtyText: String, note: String, onSuccess: () -> Unit) {
        val ins = item.value ?: return
        val qty = qtyText.toIntOrNull() ?: 0
        when {
            start == null || end == null -> message.value = "Pilih tanggal mulai dan selesai"
            LocalDate.parse(start).isBefore(LocalDate.now()) -> message.value = "Tanggal mulai tidak boleh di masa lalu"
            LocalDate.parse(end).isBefore(LocalDate.parse(start)) -> message.value = "Tanggal selesai tidak boleh sebelum tanggal mulai"
            qty < 1 -> message.value = "Jumlah minimal 1"
            qty > ins.stock -> message.value = "Jumlah melebihi stok (${ins.stock})"
            else -> viewModelScope.launch {
                submitting.value = true
                repo.createRental(ins.id, qty, start, end, note)
                    .onSuccess { message.value = "Pesanan dikirim ke pemilik"; onSuccess() }
                    .onFailure { message.value = it.message }
                submitting.value = false
            }
        }
    }
}

/** Dipakai Renter (riwayat) dan Owner (pesanan masuk). */
class RentalViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val rentals = MutableStateFlow<List<Rental>>(emptyList())
    val loading = MutableStateFlow(true)
    val error = MutableStateFlow<String?>(null)
    val receipt = MutableStateFlow<Receipt?>(null)
    private var ownerMode = false

    fun load(owner: Boolean) {
        ownerMode = owner
        viewModelScope.launch {
            loading.value = true; error.value = null
            val r = if (owner) repo.incomingRentals() else repo.myRentals()
            r.onSuccess { rentals.value = it }.onFailure { error.value = it.message }
            loading.value = false
        }
    }

    private fun act(okMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            block().onSuccess { message.value = okMsg; load(ownerMode) }.onFailure { message.value = it.message }
        }
    }

    fun cancel(id: Int) = act("Pesanan dibatalkan") { repo.cancelRental(id) }
    fun setStatus(id: Int, status: String) = act("Status diperbarui") { repo.setRentalStatus(id, status) }
    fun setPayment(id: Int, paid: Boolean) = act("Pembayaran diperbarui") { repo.setPayment(id, if (paid) "paid" else "unpaid") }
    fun createReview(rentalId: Int, rating: Int, comment: String) = act("Review tersimpan") { repo.createReview(rentalId, rating, comment) }

    fun loadReceipt(id: Int) {
        viewModelScope.launch { repo.receipt(id).onSuccess { receipt.value = it }.onFailure { message.value = it.message } }
    }
    fun clearReceipt() { receipt.value = null }
}
