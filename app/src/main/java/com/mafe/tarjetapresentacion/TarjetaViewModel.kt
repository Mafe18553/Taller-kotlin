package com.mafe.tarjetapresentacion

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class TarjetaViewModel : ViewModel() {

    var nombre by mutableStateOf("")
        private set

    fun actualizarNombre(nuevoNombre: String) {
        nombre = nuevoNombre
    }
}
