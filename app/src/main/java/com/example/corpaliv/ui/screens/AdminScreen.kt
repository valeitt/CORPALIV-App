package com.example.corpaliv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.data.remote.ContactoResponse
import com.example.corpaliv.data.remote.SolicitudResponse
import com.example.corpaliv.ui.viewmodel.AdminViewModel

private val VerdeCorpaliv = Color(0xFF176B50)
private val FondoAdmin = Color(0xFFF5F7F4)

@Composable
fun AdminScreen(
    modifier: Modifier = Modifier,
    esAdmin: Boolean,
    onSolicitarLogin: () -> Unit = {},
    viewModel: AdminViewModel = viewModel()
) {
    val colores = MaterialTheme.colorScheme
    val esOscuro = colores.background == Color(0xFF121212)
    val esAltoContraste = colores.background == Color.White &&
            colores.onBackground == Color.Black

    val fondo = when {
        esOscuro -> Color(0xFF121212)
        esAltoContraste -> Color.White
        else -> FondoAdmin
    }
    val verde = when {
        esOscuro -> Color(0xFF66D6A5)
        esAltoContraste -> Color(0xFF003D2B)
        else -> VerdeCorpaliv
    }
    val colorTarjeta = colores.surface
    val textoPrincipal = colores.onSurface
    val textoSecundario = colores.onSurfaceVariant

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = verde)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "CORPALIV",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Panel administrativo",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 33.sp
                )
                Text(
                    text = "Datos obtenidos con Authorization: Bearer <token>.",
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                )
            }
        }

        if (!esAdmin) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colorTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "🔒 Esta sección requiere rol ADMIN",
                        color = textoPrincipal,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Inicia sesión con una cuenta administrativa para ver contactos y solicitudes.",
                        color = textoSecundario,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                    Button(
                        onClick = onSolicitarLogin,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = verde,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Ir a iniciar sesión")
                    }
                }
            }
        } else {
            LaunchedEffect(Unit) {
                viewModel.cargar()
            }

            when {
                viewModel.cargando -> {
                    Text(
                        text = "Cargando datos protegidos...",
                        color = textoSecundario,
                        fontSize = 15.sp
                    )
                }

                viewModel.error != null -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colorTarjeta)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = viewModel.error.orEmpty(),
                                color = textoPrincipal,
                                fontSize = 15.sp
                            )
                            Button(onClick = { viewModel.cargar() }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                else -> {
                    Text(
                        text = "Mensajes de contacto (${viewModel.contactos.size})",
                        color = verde,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (viewModel.contactos.isEmpty()) {
                        Text(
                            text = "No hay mensajes registrados.",
                            color = textoSecundario,
                            fontSize = 15.sp
                        )
                    } else {
                        viewModel.contactos.forEach { contacto ->
                            TarjetaContacto(contacto, colorTarjeta, textoPrincipal, textoSecundario, verde)
                        }
                    }

                    Text(
                        text = "Solicitudes de colaboración (${viewModel.solicitudes.size})",
                        color = verde,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    viewModel.accionError?.let { mensaje ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (esOscuro) Color(0xFF4A2C2C) else Color(0xFFFDECEA),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Text(text = mensaje, color = textoPrincipal, fontSize = 14.sp)
                        }
                    }

                    if (viewModel.solicitudes.isEmpty()) {
                        Text(
                            text = "No hay solicitudes registradas.",
                            color = textoSecundario,
                            fontSize = 15.sp
                        )
                    } else {
                        viewModel.solicitudes.forEach { solicitud ->
                            TarjetaSolicitud(
                                solicitud = solicitud,
                                colorTarjeta = colorTarjeta,
                                textoPrincipal = textoPrincipal,
                                textoSecundario = textoSecundario,
                                verde = verde,
                                estadosSiguientes = viewModel.estadosSiguientes(solicitud.estado),
                                actualizando = viewModel.actualizandoId == solicitud.id,
                                onCambiarEstado = { estado ->
                                    viewModel.cambiarEstado(solicitud.id, estado)
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun TarjetaContacto(
    contacto: ContactoResponse,
    colorTarjeta: Color,
    textoPrincipal: Color,
    textoSecundario: Color,
    verde: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "✉️ ${contacto.nombre.orEmpty()}",
                fontWeight = FontWeight.Bold,
                color = verde,
                fontSize = 16.sp
            )
            Text(text = contacto.email.orEmpty(), color = textoSecundario, fontSize = 14.sp)
            Text(text = "Asunto: ${contacto.asunto.orEmpty()}", color = textoPrincipal, fontSize = 14.sp)
            Text(text = contacto.mensaje.orEmpty(), color = textoPrincipal, fontSize = 14.sp, lineHeight = 20.sp)
            Text(text = "Fecha: ${contacto.fecha.orEmpty()}", color = textoSecundario, fontSize = 12.sp)
        }
    }
}

@Composable
private fun TarjetaSolicitud(
    solicitud: SolicitudResponse,
    colorTarjeta: Color,
    textoPrincipal: Color,
    textoSecundario: Color,
    verde: Color,
    estadosSiguientes: List<String>,
    actualizando: Boolean,
    onCambiarEstado: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "🤝 ${solicitud.nombre.orEmpty()}",
                fontWeight = FontWeight.Bold,
                color = verde,
                fontSize = 16.sp
            )
            Text(text = solicitud.email.orEmpty(), color = textoSecundario, fontSize = 14.sp)
            Text(text = "Tipo: ${solicitud.tipo.orEmpty()}", color = textoPrincipal, fontSize = 14.sp)
            Box(
                modifier = Modifier
                    .background(verde.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "Estado: ${solicitud.estado.orEmpty()}",
                    color = verde,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(text = solicitud.mensaje.orEmpty(), color = textoPrincipal, fontSize = 14.sp, lineHeight = 20.sp)
            Text(text = "Fecha: ${solicitud.fecha.orEmpty()}", color = textoSecundario, fontSize = 12.sp)

            if (estadosSiguientes.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    estadosSiguientes.forEach { estado ->
                        Button(
                            onClick = { onCambiarEstado(estado) },
                            modifier = Modifier.weight(1f),
                            enabled = !actualizando,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (estado == "DESCARTADO") {
                                    Color(0xFF9C4A4A)
                                } else {
                                    verde
                                },
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (actualizando) "..." else estado,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
