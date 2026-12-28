package com.example.sewanada.ui.owner

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.sewanada.data.local.FileHelper
import com.example.sewanada.ui.common.*
import com.example.sewanada.ui.renter.RentalViewModel

// ===================== ALAT SAYA =====================
@Composable
fun OwnerItemsScreen(onAdd: () -> Unit, onEdit: (Int) -> Unit, vm: OwnerItemsViewModel = viewModel()) {
    val items by vm.items.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    var deleteId by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) { vm.load() }
    MessageEffect(vm)

    Box(Modifier.fillMaxSize()) {
        when {
            loading && items.isEmpty() -> LoadingBox()
            error != null -> ErrorState(error!!, vm::load)
            items.isEmpty() -> EmptyState("Belum ada alat. Tekan + untuk menambah.")
            else -> LazyColumn(contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items, key = { it.id }) { i ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PhotoImage(i.photo, Modifier.size(80.dp).clip(RoundedCornerShape(10.dp)))
                            Column(Modifier.weight(1f)) {
                                Text(i.name, fontWeight = FontWeight.Bold)
                                Text("${i.categoryName ?: "-"} • stok ${i.stock}", style = MaterialTheme.typography.bodySmall)
                                Text("${rupiah(i.pricePerDay)} / hari", color = MaterialTheme.colorScheme.primary)
                            }
                            Column {
                                IconButton(onClick = { onEdit(i.id) }) { Icon(Icons.Default.Edit, "Ubah") }
                                IconButton(onClick = { deleteId = i.id }) { Icon(Icons.Default.Delete, "Hapus") }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(onClick = onAdd, modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)) {
            Icon(Icons.Default.Add, "Tambah alat")
        }
    }
    deleteId?.let { id ->
        ConfirmDialog("Hapus alat", "Alat yang punya riwayat sewa akan dinonaktifkan.",
            onConfirm = { vm.delete(id); deleteId = null }, onDismiss = { deleteId = null })
    }
}

// ===================== FORM ALAT =====================
@Composable
fun ItemFormScreen(id: Int, onDone: () -> Unit, vm: ItemFormViewModel = viewModel()) {
    val ctx = LocalContext.current
    val cats by vm.categories.collectAsState()
    val existing by vm.item.collectAsState()
    val ready by vm.ready.collectAsState()
    val saving by vm.saving.collectAsState()
    LaunchedEffect(id) { vm.load(id) }
    MessageEffect(vm)
    if (!ready) return LoadingBox()

    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var brand by remember(existing) { mutableStateOf(existing?.brand ?: "") }
    var categoryId by remember(existing) { mutableStateOf(existing?.categoryId) }
    var price by remember(existing) { mutableStateOf(existing?.pricePerDay?.toLong()?.toString() ?: "") }
    var stock by remember(existing) { mutableStateOf(existing?.stock?.toString() ?: "1") }
    var condition by remember(existing) { mutableStateOf(existing?.condition ?: "baik") }
    var desc by remember(existing) { mutableStateOf(existing?.description ?: "") }
    var photo by remember { mutableStateOf<ByteArray?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { photo = FileHelper.uriToJpegBytes(ctx, it) }
    }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), Arrangement.spacedBy(10.dp)) {
        if (photo != null)
            AsyncImage(photo, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)))
        else PhotoImage(existing?.photo, Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)))
        OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("Pilih foto dari galeri") }
        OutlinedTextField(name, { name = it }, label = { Text("Nama alat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(brand, { brand = it }, label = { Text("Merek") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        DropdownField("Kategori", cats, cats.firstOrNull { it.id == categoryId }, { it.name }) { categoryId = it.id }
        OutlinedTextField(price, { price = it.filter(Char::isDigit) }, label = { Text("Harga per hari (Rp)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(stock, { stock = it.filter(Char::isDigit) }, label = { Text("Stok (unit)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
        DropdownField("Kondisi", listOf("baru", "baik", "cukup"), condition, { it }) { condition = it }
        OutlinedTextField(desc, { desc = it }, label = { Text("Deskripsi") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { vm.save(id, name, brand, categoryId, price, stock, condition, desc, photo, onDone) },
            enabled = !saving, modifier = Modifier.fillMaxWidth()
        ) { if (saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Simpan") }
    }
}

// ===================== PESANAN MASUK =====================
@Composable
fun IncomingScreen(vm: RentalViewModel = viewModel()) {
    val rentals by vm.rentals.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    LaunchedEffect(Unit) { vm.load(owner = true) }
    MessageEffect(vm)

    when {
        loading && rentals.isEmpty() -> LoadingBox()
        error != null -> ErrorState(error!!) { vm.load(true) }
        rentals.isEmpty() -> EmptyState("Belum ada pesanan masuk")
        else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(rentals, key = { it.id }) { r ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(r.instrumentName ?: "-", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            StatusChip(r.status)
                        }
                        Text("Penyewa: ${r.renterName ?: "-"}")
                        Text("${r.startDate} s.d. ${r.endDate} (${r.totalDays} hari) • ${r.quantity} unit")
                        Text(rupiah(r.totalPrice), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        if (!r.note.isNullOrBlank()) Text("Catatan: ${r.note}", style = MaterialTheme.typography.bodySmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Lunas", Modifier.weight(1f))
                            Switch(checked = r.paymentStatus == "paid", onCheckedChange = { vm.setPayment(r.id, it) })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            when (r.status) {
                                "pending" -> {
                                    Button(onClick = { vm.setStatus(r.id, "approved") }) { Text("Setujui") }
                                    OutlinedButton(onClick = { vm.setStatus(r.id, "rejected") }) { Text("Tolak") }
                                }
                                "approved" -> {
                                    Button(onClick = { vm.setStatus(r.id, "ongoing") }) { Text("Tandai dipinjam") }
                                    OutlinedButton(onClick = { vm.setStatus(r.id, "cancelled") }) { Text("Batalkan") }
                                }
                                "ongoing" -> Button(onClick = { vm.setStatus(r.id, "returned") }) { Text("Tandai dikembalikan") }
                            }
                        }
                    }
                }
            }
        }
    }
}
