package com.example.sewanada.ui.common

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import coil.compose.AsyncImage
import com.example.sewanada.Config
import kotlinx.coroutines.flow.MutableStateFlow
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

/** Basis semua ViewModel: menyediakan pesan sekali tampil (toast). */
abstract class BaseViewModel : ViewModel() {
    val message = MutableStateFlow<String?>(null)
    fun clearMessage() { message.value = null }
}

@Composable
fun MessageEffect(vm: BaseViewModel) {
    val ctx = LocalContext.current
    val msg by vm.message.collectAsState()
    LaunchedEffect(msg) {
        msg?.let { Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show(); vm.clearMessage() }
    }
}

fun rupiah(v: Double): String = NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(v)

@Composable
fun LoadingBox() = Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }

@Composable
fun EmptyState(text: String) = Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) {
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun ErrorState(text: String, onRetry: () -> Unit) = Column(
    Modifier.fillMaxSize().padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally
) {
    Text(text, color = MaterialTheme.colorScheme.error)
    Spacer(Modifier.height(12.dp))
    Button(onClick = onRetry) { Text("Coba lagi") }
}

/** Gambar dari server (Coil menyimpan cache gambar di disk perangkat). */
@Composable
fun PhotoImage(path: String?, modifier: Modifier = Modifier) {
    if (path.isNullOrBlank()) {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), Alignment.Center) {
            Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        AsyncImage(
            model = Config.BASE_URL.trimEnd('/') + path,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun StatusChip(status: String) {
    val (label, color) = when (status) {
        "pending" -> "Menunggu" to Color(0xFFF9A825)
        "approved" -> "Disetujui" to Color(0xFF1E88E5)
        "ongoing" -> "Dipinjam" to Color(0xFF8E24AA)
        "returned" -> "Dikembalikan" to Color(0xFF2E7D32)
        "rejected" -> "Ditolak" to Color(0xFFC62828)
        "cancelled" -> "Dibatalkan" to Color(0xFF757575)
        else -> status to Color.Gray
    }
    Text(
        label, color = Color.White, style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(color).padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

@Composable
fun ConfirmDialog(title: String, text: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) }, text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Ya") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

/** Tombol pemilih tanggal; menghasilkan string yyyy-MM-dd. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateButton(label: String, value: String?, modifier: Modifier = Modifier, onPick: (String) -> Unit) {
    var show by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { show = true }, modifier = modifier) { Text(value ?: label) }
    if (show) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    show = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Batal") } }
        ) { DatePicker(state = state) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownField(
    label: String, options: List<T>, selected: T?, text: (T) -> String,
    modifier: Modifier = Modifier, onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selected?.let(text) ?: "", onValueChange = {}, readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { o ->
                DropdownMenuItem(text = { Text(text(o)) }, onClick = { onSelect(o); expanded = false })
            }
        }
    }
}
