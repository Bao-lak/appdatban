package com.example.appdatban.presentation.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProfileScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Cá nhân")
        // TODO: show avatar, name, email, logout button
        Button(onClick = { /* logout */ }, modifier = Modifier.padding(top = 12.dp)) {
            Text("Đăng xuất")
        }
    }
}

