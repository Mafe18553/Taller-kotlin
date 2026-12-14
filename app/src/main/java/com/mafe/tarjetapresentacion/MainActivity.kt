package com.mafe.tarjetapresentacion

import android.os.Bundle
import android.util.Log
import android.content.Intent
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onStart() {
        super.onStart()
        Log.d("CicloVida", "La pantalla inició")
    }

    override fun onResume() {
        super.onResume()
        Log.d("CicloVida", "La pantalla está activa")
    }

    override fun onPause() {
        super.onPause()
        Log.d("CicloVida", "La pantalla está en pausa")
    }

    override fun onStop() {
        super.onStop()
        Log.d("CicloVida", "La pantalla se detuvo")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("CicloVida", "La pantalla se destruyó")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val viewModel = ViewModelProvider(this)
            .get(TarjetaViewModel::class.java)

        val preferencias = getSharedPreferences(
            "MisPreferencias",
            MODE_PRIVATE
        )

        val nombreGuardado =
            preferencias.getString("nombre", "") ?: ""

        viewModel.actualizarNombre(nombreGuardado)

        setContent {
            MaterialTheme {
                TarjetaPresentacion(viewModel)
            }
        }
    }
}

@Composable
fun TarjetaPresentacion(viewModel: TarjetaViewModel) {

    val context = LocalContext.current

    val baseDatos = remember {
        TareaDatabase.obtenerBaseDatos(context)
    }

    val dao = remember {
        baseDatos.tareaDao()
    }

    val tareas = remember {
        mutableStateListOf<Tarea>()
    }

    var nuevaTarea by remember {
        mutableStateOf("")
    }

    var mostrarError by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val lista = withContext(Dispatchers.IO) {
            dao.todas()
        }

        tareas.clear()
        tareas.addAll(lista)
    }

    val intereses = listOf(
        "Desarrollo de software",
        "Tecnologia",
        "Diseno de sistemas web"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3EDFA))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Maria Fernanda Rodriguez",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF512A78)
        )

        Image(
            painter = painterResource(id = R.drawable.ic_persona),
            contentDescription = "Imagen de presentación",
            modifier = Modifier.size(100.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Estudiante de Software",
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Mi presentacion",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Estoy aprendiendo programacion y desarrollo de software. Ficha: 3478025"
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = viewModel.nombre,
            onValueChange = {
                viewModel.actualizarNombre(it)

                context.getSharedPreferences(
                    "MisPreferencias",
                    Context.MODE_PRIVATE
                )
                    .edit()
                    .putString("nombre", it)
                    .apply()
            },
            label = {
                Text("Escribe tu nombre")
            },
            singleLine = true
        )

        if (viewModel.nombre.isBlank() && mostrarError) {
            Text(
                text = "Debes escribir tu nombre",
                color = Color.Red
            )
        }

        Button(
            onClick = {
                if (viewModel.nombre.isBlank()) {
                    mostrarError = true
                } else {
                    val intent = Intent(
                        context,
                        SegundaActivity::class.java
                    )
                    intent.putExtra("NOMBRE", viewModel.nombre)
                    context.startActivity(intent)
                }
            }
        ) {
            Text("Conóceme")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Mis intereses:",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        intereses.forEach { interes ->
            Text(
                text = "• $interes",
                modifier = Modifier.padding(3.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Mi lista de tareas",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = Color(0xFF512A78)
        )

        OutlinedTextField(
            value = nuevaTarea,
            onValueChange = {
                nuevaTarea = it
            },
            label = {
                Text("Escribe una tarea")
            },
            singleLine = true
        )

        Button(
            onClick = {
                if (nuevaTarea.isNotBlank()) {

                    val tarea = Tarea(
                        titulo = nuevaTarea.trim()
                    )

                    scope.launch {
                        withContext(Dispatchers.IO) {
                            dao.insertar(tarea)
                        }

                        val lista = withContext(Dispatchers.IO) {
                            dao.todas()
                        }

                        tareas.clear()
                        tareas.addAll(lista)

                        nuevaTarea = ""
                    }
                }
            }
        ) {
            Text("Agregar tarea")
        }

        Text(
            text = "Toca una tarea para eliminarla",
            fontSize = 12.sp
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(
                items = tareas,
                key = { it.id }
            ) { tarea ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    dao.eliminar(tarea)
                                }

                                tareas.remove(tarea)
                            }
                        }
                ) {
                    Text(
                        text = tarea.titulo,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}