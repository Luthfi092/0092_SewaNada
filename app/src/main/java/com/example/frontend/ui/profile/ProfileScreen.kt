package com.example.sewanada.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sewanada.data.model.User
import com.example.sewanada.data.remote.ServiceLocator
import com.example.sewanada.ui.common.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : BaseViewModel() {
    private val repo = ServiceLocator.repo
    val user = MutableStateFlow<User?>(null)

    fun load() {
        viewModelScope.launch { repo.me().onSuccess { user.value = it }.onFailure { message.value = it.message } }
    }

    fun save(name: String, phone: String, shop: String, address: String) {
        if (name.isBlank()) { message.value = "Nama wajib diisi"; return }
        viewModelScope.launch {
            repo.updateMe(name.trim(), phone.trim(), shop.trim(), address.trim())
                .onSuccess { user.value = it; message.value = "Profil diperbarui" }
                .onFailure { message.value = it.message }
        }
    }

    /** Menghapus token -> sesi berubah menjadi LoggedOut -> UI kembali ke login. */
    fun logout() { viewModelScope.launch { repo.logout() } }
}

@Composable
fun ProfileScreen(vm: ProfileViewModel = viewModel()) {
    val user by vm.user.collectAsState()
    var confirmLogout by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { vm.load() }
    MessageEffect(vm)

    val u = user ?: return LoadingBox()
    var name by remember(u) { mutableStateOf(u.name) }
    var phone by remember(u) { mutableStateOf(u.phone ?: "") }
    var shop by remember(u) { mutableStateOf(u.shopName ?: "") }
    var address by remember(u) { mutableStateOf(u.address ?: "") }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), Arrangement.spacedBy(10.dp)) {
        Text(u.email, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Peran: ${when (u.role) { "owner" -> "Pemilik Toko"; "admin" -> "Admin"; else -> "Penyewa" }}",
            color = MaterialTheme.colorScheme.primary)
        OutlinedTextField(name, { name = it }, label = { Text("Nama") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(phone, { phone = it }, label = { Text("No. telepon") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (u.role == "owner")
            OutlinedTextField(shop, { shop = it }, label = { Text("Nama toko") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(address, { address = it }, label = { Text("Alamat") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Button(onClick = { vm.save(name, phone, shop, address) }, modifier = Modifier.fillMaxWidth()) { Text("Simpan Perubahan") }
        OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) { Text("Keluar") }
    }
    if (confirmLogout)
        ConfirmDialog("Keluar", "Yakin ingin keluar dari akun?", { vm.logout(); confirmLogout = false }, { confirmLogout = false })
}
