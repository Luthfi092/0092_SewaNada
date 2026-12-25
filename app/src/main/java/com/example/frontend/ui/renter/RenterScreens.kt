package com.example.sewanada.ui.renter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sewanada.data.local.FileHelper
import com.example.sewanada.data.model.Instrument
import com.example.sewanada.data.model.Rental
import com.example.sewanada.ui.common.*

private fun stars(n: Int) = "★".repeat(n) + "☆".repeat(5 - n)

// ===================== BERANDA / KATALOG =====================
@Composable
fun HomeScreen(onOpen: (Int) -> Unit, vm: CatalogViewModel = viewModel()) {
    val items by vm.items.collectAsState()
    val cats by vm.categories.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val search by vm.search.collectAsState()
    val selected by vm.categoryId.collectAsState()
    val from by vm.from.collectAsState()
    val to by vm.to.collectAsState()

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = search, onValueChange = { vm.search.value = it },
            label = { Text("Cari nama, merek, atau kategori") }, singleLine = true,
            trailingIcon = { IconButton(onClick = vm::load) { Icon(Icons.Default.Search, "Cari") } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { vm.load() }),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // LazyRow kategori diberi fillMaxWidth agar dapat digeser dengan benar
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { FilterChip(selected == null, { vm.selectCategory(null) }, label = { Text("Semua") }) }
            items(cats) { c -> FilterChip(selected == c.id, { vm.selectCategory(c.id) }, label = { Text(c.name) }) }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            DateButton("Tersedia dari", from, Modifier.weight(1f)) { vm.setFrom(it) }
            DateButton("sampai", to, Modifier.weight(1f)) { vm.setTo(it) }
            if (from != null || to != null) TextButton(onClick = vm::clearDates) { Text("Reset") }
        }
        when {
            loading -> LoadingBox()
            error != null -> ErrorState(error!!, vm::load)
            items.isEmpty() -> EmptyState("Tidak ada alat yang cocok")
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items, key = { it.id }) { InstrumentCard(it) { onOpen(it.id) } }
            }
        }
    }
}

@Composable
fun InstrumentCard(i: Instrument, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PhotoImage(i.photo, Modifier.size(92.dp).clip(RoundedCornerShape(10.dp)))
            Column(Modifier.weight(1f)) {
                Text(i.name, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("${i.categoryName ?: "-"} • ${i.brand ?: "-"}", style = MaterialTheme.typography.bodySmall)
                Text(i.shopName ?: i.ownerName ?: "", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text("${rupiah(i.pricePerDay)} / hari", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Text(
                    (i.avgRating?.let { "★ $it" } ?: "Belum ada rating") + "  •  stok ${i.stock}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ===================== DETAIL ALAT =====================
@Composable
fun DetailScreen(
    id: Int, userId: Int, role: String, onRent: (Int) -> Unit, onBack: () -> Unit,
    vm: DetailViewModel = viewModel()
) {
    val item by vm.item.collectAsState()
    val reviews by vm.reviews.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    var editing by remember { mutableStateOf<Int?>(null) }
    var deleting by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(id) { vm.load(id) }
    MessageEffect(vm)

    val i = item
    when {
        loading && i == null -> LoadingBox()
        i == null -> ErrorState(error ?: "Alat tidak ditemukan") { vm.load(id) }
        else -> LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                PhotoImage(i.photo, Modifier.fillMaxWidth().height(230.dp))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(i.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${i.categoryName ?: "-"} • ${i.brand ?: "-"} • Kondisi: ${i.condition ?: "-"}")
                    Text("${rupiah(i.pricePerDay)} / hari", style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text((i.avgRating?.let { "★ $it" } ?: "Belum ada rating") + "  •  stok ${i.stock} unit")
                    Text("Pemilik: ${i.shopName ?: i.ownerName ?: "-"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (!i.description.isNullOrBlank()) Text(i.description)
                    if (role == "renter") {
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { onRent(i.id) }, enabled = i.stock > 0, modifier = Modifier.fillMaxWidth()) { Text("Sewa Sekarang") }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Ulasan (${reviews.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (reviews.isEmpty()) Text("Belum ada ulasan", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(reviews, key = { it.id }) { r ->
                Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(r.userName ?: "Pengguna", fontWeight = FontWeight.SemiBold)
                            Text(stars(r.rating), color = MaterialTheme.colorScheme.tertiary)
                            if (!r.comment.isNullOrBlank()) Text(r.comment)
                        }
                        if (r.userId == userId) {
                            IconButton(onClick = { editing = r.id }) { Icon(Icons.Default.Edit, "Ubah") }
                            IconButton(onClick = { deleting = r.id }) { Icon(Icons.Default.Delete, "Hapus") }
                        }
                    }
                }
            }
        }
    }

    editing?.let { rid ->
        val r = reviews.firstOrNull { it.id == rid }
        if (r != null) ReviewDialog("Ubah Ulasan", r.rating, r.comment ?: "",
            onSubmit = { rt, c -> vm.updateReview(rid, rt, c); editing = null }, onDismiss = { editing = null })
    }
    deleting?.let { rid ->
        ConfirmDialog("Hapus ulasan", "Yakin ingin menghapus ulasan ini?",
            onConfirm = { vm.deleteReview(rid); deleting = null }, onDismiss = { deleting = null })
    }
}

@Composable
fun ReviewDialog(
    title: String, initialRating: Int = 5, initialComment: String = "",
    onSubmit: (Int, String) -> Unit, onDismiss: () -> Unit
) {
    var rating by remember { mutableIntStateOf(initialRating) }
    var comment by remember { mutableStateOf(initialComment) }
    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row { (1..5).forEach { n ->
                    Text(if (n <= rating) "★" else "☆", style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.clickable { rating = n })
                } }
                OutlinedTextField(comment, { comment = it }, label = { Text("Komentar") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = { TextButton(onClick = { onSubmit(rating, comment.trim()) }) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

// ===================== FORM SEWA =====================
@Composable
fun RentFormScreen(id: Int, onDone: () -> Unit, vm: RentFormViewModel = viewModel()) {
    val item by vm.item.collectAsState()
    val submitting by vm.submitting.collectAsState()
    var start by remember { mutableStateOf<String?>(null) }
    var end by remember { mutableStateOf<String?>(null) }
    var qty by remember { mutableStateOf("1") }
    var note by remember { mutableStateOf("") }
    LaunchedEffect(id) { vm.load(id) }
    MessageEffect(vm)

    val i = item ?: return LoadingBox()
    val est = vm.estimate(start, end, qty.toIntOrNull() ?: 0)

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), Arrangement.spacedBy(12.dp)) {
        Text("Sewa ${i.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("${rupiah(i.pricePerDay)} / hari • stok ${i.stock}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateButton("Tanggal mulai", start, Modifier.weight(1f)) { start = it }
            DateButton("Tanggal selesai", end, Modifier.weight(1f)) { end = it }
        }
        OutlinedTextField(qty, { qty = it.filter(Char::isDigit) }, label = { Text("Jumlah unit") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(note, { note = it }, label = { Text("Catatan (opsional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("Estimasi biaya", style = MaterialTheme.typography.labelLarge)
                if (est != null) {
                    Text("${est.first} hari × ${qty.toIntOrNull() ?: 0} unit")
                    Text(rupiah(est.second), style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                } else Text("Lengkapi tanggal dan jumlah", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Total akhir dihitung ulang oleh server.", style = MaterialTheme.typography.bodySmall)
            }
        }
        Button(onClick = { vm.submit(start, end, qty, note.trim(), onDone) }, enabled = !submitting, modifier = Modifier.fillMaxWidth()) {
            if (submitting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Kirim Pesanan")
        }
    }
}

// ===================== RIWAYAT SEWA =====================
@Composable
fun HistoryScreen(vm: RentalViewModel = viewModel()) {
    val rentals by vm.rentals.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val receipt by vm.receipt.collectAsState()
    val ctx = LocalContext.current
    var cancelId by remember { mutableStateOf<Int?>(null) }
    var reviewFor by remember { mutableStateOf<Rental?>(null) }
    var receiptText by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { vm.load(owner = false) }
    MessageEffect(vm)

    LaunchedEffect(receipt) {
        receipt?.let {
            FileHelper.saveReceipt(ctx, it)
            receiptText = FileHelper.readReceipt(ctx, it.id)
            vm.clearReceipt()
        }
    }

    when {
        loading && rentals.isEmpty() -> LoadingBox()
        error != null -> ErrorState(error!!) { vm.load(false) }
        rentals.isEmpty() -> EmptyState("Belum ada riwayat sewa")
        else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(rentals, key = { it.id }) { r ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(r.instrumentName ?: "-", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            StatusChip(r.status)
                        }
                        Text("${r.startDate} s.d. ${r.endDate} (${r.totalDays} hari) • ${r.quantity} unit")
                        Text(rupiah(r.totalPrice), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Text("Pembayaran: ${if (r.paymentStatus == "paid") "Lunas" else "Belum dibayar"}",
                            style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { vm.loadReceipt(r.id) }) { Text("Nota") }
                            if (r.status == "pending") OutlinedButton(onClick = { cancelId = r.id }) { Text("Batalkan") }
                            if (r.status == "returned" && (r.hasReview ?: 0) == 0)
                                Button(onClick = { reviewFor = r }) { Text("Beri Review") }
                        }
                    }
                }
            }
        }
    }

    cancelId?.let { id ->
        ConfirmDialog("Batalkan pesanan", "Pesanan yang masih menunggu akan dibatalkan.",
            onConfirm = { vm.cancel(id); cancelId = null }, onDismiss = { cancelId = null })
    }
    reviewFor?.let { r ->
        ReviewDialog("Review ${r.instrumentName}",
            onSubmit = { rt, c -> vm.createReview(r.id, rt, c); reviewFor = null }, onDismiss = { reviewFor = null })
    }
    receiptText?.let { t ->
        AlertDialog(
            onDismissRequest = { receiptText = null }, title = { Text("Nota (tersimpan di perangkat)") },
            text = { Text(t, style = MaterialTheme.typography.bodySmall, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                modifier = Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = { receiptText = null }) { Text("Tutup") } }
        )
    }
}