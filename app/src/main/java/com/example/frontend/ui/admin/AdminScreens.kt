package com.example.sewanada.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sewanada.data.model.Category
import com.example.sewanada.ui.common.*

// ===================== KATEGORI =====================
@Composable
fun CategoriesScreen(vm: AdminCategoryViewModel = viewModel()) {
    val items by vm.items.collectAsState()
    val loading by vm.loading.collectAsState()
    val search by vm.search.collectAsState()
    var editing by remember { mutableStateOf<Category?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Category?>(null) }
    LaunchedEffect(Unit) { vm.load() }
    MessageEffect(vm)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                search, { vm.search.value = it }, label = { Text("Cari kategori") }, singleLine = true,
                trailingIcon = { IconButton(onClick = vm::load) { Icon(Icons.Default.Search, "Cari") } },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { vm.load() }),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            when {
                loading && items.isEmpty() -> LoadingBox()
                items.isEmpty() -> EmptyState("Belum ada kategori")
                else -> LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items, key = { it.id }) { c ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, fontWeight = FontWeight.Bold)
                                    if (!c.description.isNullOrBlank()) Text(c.description, style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { editing = c }) { Icon(Icons.Default.Edit, "Ubah") }
                                IconButton(onClick = { deleting = c }) { Icon(Icons.Default.Delete, "Hapus") }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(onClick = { creating = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)) {
            Icon(Icons.Default.Add, "Tambah kategori")
        }
    }

    if (creating || editing != null) {
        val target = editing
        var name by remember(target) { mutableStateOf(target?.name ?: "") }
        var desc by remember(target) { mutableStateOf(target?.description ?: "") }
        val close = { creating = false; editing = null }
        AlertDialog(
            onDismissRequest = close,
            title = { Text(if (target == null) "Tambah Kategori" else "Ubah Kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Nama") }, singleLine = true)
                    OutlinedTextField(desc, { desc = it }, label = { Text("Deskripsi") }, minLines = 2)
                }
            },
            confirmButton = { TextButton(onClick = { vm.save(target?.id, name, desc, close) }) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = close) { Text("Batal") } }
        )
    }
    deleting?.let { c ->
        ConfirmDialog("Hapus kategori", "Hapus \"${c.name}\"? Kategori yang masih dipakai alat tidak dapat dihapus.",
            onConfirm = { vm.delete(c.id); deleting = null }, onDismiss = { deleting = null })
    }
}

// ===================== PENGGUNA =====================
@Composable
fun UsersScreen(selfId: Int, vm: AdminUserViewModel = viewModel()) {
    val users by vm.users.collectAsState()
    val loading by vm.loading.collectAsState()
    val search by vm.search.collectAsState()
    var deleting by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) { vm.load() }
    MessageEffect(vm)

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            search, { vm.search.value = it }, label = { Text("Cari nama atau email") }, singleLine = true,
            trailingIcon = { IconButton(onClick = vm::load) { Icon(Icons.Default.Search, "Cari") } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { vm.load() }),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        when {
            loading && users.isEmpty() -> LoadingBox()
            users.isEmpty() -> EmptyState("Pengguna tidak ditemukan")
            else -> LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(users, key = { it.id }) { u ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(u.name, fontWeight = FontWeight.Bold)
                                    Text(u.email, style = MaterialTheme.typography.bodySmall)
                                }
                                if (u.id != selfId)
                                    IconButton(onClick = { deleting = u.id }) { Icon(Icons.Default.Delete, "Hapus") }
                            }
                            if (u.id != selfId)
                                DropdownField("Peran", listOf("renter", "owner", "admin"), u.role, { it }) { vm.setRole(u.id, it) }
                            else Text("Peran: ${u.role} (akunmu)", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
    deleting?.let { id ->
        ConfirmDialog("Hapus pengguna", "Pengguna yang masih punya alat atau pesanan tidak dapat dihapus.",
            onConfirm = { vm.delete(id); deleting = null }, onDismiss = { deleting = null })
    }
}
