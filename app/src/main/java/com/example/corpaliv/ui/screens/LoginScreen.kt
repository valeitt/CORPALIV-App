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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.ui.viewmodel.AuthViewModel

private val VerdeCorpaliv = Color(0xFF176B50)
private val FondoLogin = Color(0xFFF5F7F4)

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(),
    onLoginSuccess: () -> Unit = {}
) {
    val colores = MaterialTheme.colorScheme
    val esOscuro = colores.background == Color(0xFF121212)
    val esAltoContraste = colores.background == Color.White &&
            colores.onBackground == Color.Black

    val fondo = when {
        esOscuro -> Color(0xFF121212)
        esAltoContraste -> Color.White
        else -> FondoLogin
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
                    text = "Acceso administrativo",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 33.sp
                )
                Text(
                    text = "Inicia sesión para consultar el rol de tu cuenta y habilitar las acciones de administración.",
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                )
            }
        }

        if (viewModel.sesionIniciada) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colorTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "✅ Sesión iniciada",
                        color = verde,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Correo: ${viewModel.emailSesion}",
                        color = textoPrincipal,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (viewModel.esAdmin) {
                            "Rol: ADMIN — tienes permisos de administración."
                        } else {
                            "Rol: ${viewModel.rol.ifBlank { "USER" }} — sin permisos de administración."
                        },
                        color = textoPrincipal,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Button(
                        onClick = { viewModel.validarToken() },
                        enabled = !viewModel.validando,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = verde,
                            contentColor = Color.White
                        )
                    ) {
                        Text(if (viewModel.validando) "Validando..." else "Validar token contra el servidor")
                    }
                    viewModel.validacion?.let { mensaje ->
                        Text(
                            text = mensaje,
                            color = textoSecundario,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                    Button(
                        onClick = { viewModel.cerrarSesion() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (esOscuro) Color(0xFF37474F) else Color(0xFF6B4A4A),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Cerrar sesión")
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colorTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = viewModel.correo,
                        onValueChange = { viewModel.actualizarCorreo(it) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Correo electrónico") },
                        placeholder = { Text("admin@corpaliv.cl") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = verde,
                            focusedLabelColor = verde,
                            cursorColor = verde
                        )
                    )

                    OutlinedTextField(
                        value = viewModel.clave,
                        onValueChange = { viewModel.actualizarClave(it) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Contraseña") },
                        placeholder = { Text("Admin123!") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = verde,
                            focusedLabelColor = verde,
                            cursorColor = verde
                        )
                    )

                    viewModel.error?.let { mensaje ->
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

                    Button(
                        onClick = { viewModel.iniciarSesion(onLoginSuccess) },
                        enabled = !viewModel.cargando && viewModel.correo.isNotBlank() && viewModel.clave.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = verde,
                            contentColor = Color.White
                        )
                    ) {
                        Text(if (viewModel.cargando) "Iniciando sesión..." else "Iniciar sesión")
                    }

                    Text(
                        text = "La sesión se guarda en este dispositivo. El token se usa para futuras acciones protegidas.",
                        color = textoSecundario,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🔐 Conexión: http://10.0.2.2:8080",
                color = textoSecundario,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
