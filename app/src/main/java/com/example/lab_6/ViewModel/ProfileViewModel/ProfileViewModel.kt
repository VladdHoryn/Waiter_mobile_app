package com.example.lab_6.ViewModel.ProfileViewModel

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProfileViewModel : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name

    fun setName(newName: String) {
        _name.value = newName
    }
}

//@Composable
//fun ProfileTab(viewModel: ProfileViewModel = viewModel()) {
//    val name by viewModel.name.collectAsStateWithLifecycle()
//
//    Column(Modifier.padding(16.dp)) {
//        Text("Профіль офіціанта")
//
//        OutlinedTextField(
//            value = name,
//            onValueChange = { viewModel.setName(it) },
//            modifier = Modifier.fillMaxWidth()
//        )
//    }
//}