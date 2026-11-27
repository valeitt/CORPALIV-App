package com.example.corpaliv.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.R
import com.example.corpaliv.data.remote.ProgramaDto
import com.example.corpaliv.ui.viewmodel.ProgramasViewModel
import kotlinx.coroutines.delay

private val VerdeCorpaliv = Color(0xFF176B50)
private val FondoProgramas = Color(0xFFF5F7F4)
private val VerdeSuave = Color(0xFFE4F1E9)

private val imagenesProgramas = listOf(
    R.drawable.escuela_jan_van_dijk,
    R.drawable.albalab_cumple_un_ano,
    R.drawable.inclusion_laboral,
    R.drawable.taller
)

@Composable
fun ProgramasScreen(
    modifier: Modifier = Modifier,
    viewModel: ProgramasViewModel = viewModel()
) {
    var busqueda by remember { mutableStateOf("") }

    val colores = MaterialTheme.colorScheme
    val fondo = when {
        colores.background == Color.White && colores.onBackground == Color.Black -> Color.White
        colores.background == Color(0xFF121212) -> Color(0xFF121212)
        else -> FondoProgramas
    }
    val colorTextoSecundario = colores.onSurfaceVariant
    val verde = if (colores.background == Color(0xFF121212)) Color(0xFF278A68)
    else if (colores.background == Color.White && colores.onBackground == Color.Black) Color(0xFF003D2B)
    else VerdeCorpaliv
    val fondoSuave = if (colores.background == Color(0xFF121212)) Color(0xFF263A33)
    else if (colores.background == Color.White && colores.onBackground == Color.Black) Color(0xFFE8F3EE)
    else VerdeSuave

    LaunchedEffect(busqueda) {
        delay(350)
        viewModel.cargar(busqueda)
    }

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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "CORPALIV",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Nuestros programas",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 33.sp
                )
                Text(
                    text = "Acompañamos el desarrollo de personas con discapacidad múltiple, promoviendo oportunidades de aprendizaje, participación e inclusión.",
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Dos espacios, un propósito",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = verde
            )
            Text(
                text = "CORPALIV desarrolla su labor mediante el trabajo educativo y la promoción de oportunidades sociolaborales.",
                fontSize = 15.sp,
                color = colorTextoSecundario,
                lineHeight = 22.sp
            )
        }

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            label = { Text("Buscar programas") },
            placeholder = { Text("Ej. Escuela, educación, inclusión...") },
            leadingIcon = { Text("🔎") },
            trailingIcon = {
                if (busqueda.isNotBlank()) {
                    TextButton(onClick = { busqueda = "" }) {
                        Text("Limpiar")
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = verde,
                focusedLabelColor = verde,
                cursorColor = verde
            )
        )

        when {
            viewModel.cargando -> {
                Text(
                    text = "Cargando programas desde la API...",
                    color = colorTextoSecundario,
                    fontSize = 15.sp
                )
            }

            viewModel.error != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colores.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = viewModel.error.orEmpty(),
                            color = colores.onSurface,
                            fontSize = 15.sp
                        )
                        Button(onClick = { viewModel.cargar(busqueda) }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            viewModel.programas.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colores.surface)
                ) {
                    Text(
                        text = "No encontramos programas para \"$busqueda\". Prueba con otra palabra.",
                        modifier = Modifier.padding(18.dp),
                        color = colores.onSurface,
                        fontSize = 15.sp
                    )
                }
            }

            else -> {
                viewModel.programas.forEachIndexed { indice, programa ->
                    TarjetaProgramaApi(
                        programa = programa,
                        indice = indice,
                        verde = verde,
                        fondo = fondoSuave,
                        colorTitulo = colorTextoSecundario,
                        colorTexto = colores.onSurface,
                        colorTarjeta = colores.surface
                    )
                }
            }
        }

        Text(
            text = "Nuestros valores",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = verde
        )
        TarjetaValor("🤝", "Compromiso", "Trabajar por el desarrollo y la inclusión.", colores.surface, verde, colores.onSurface, fondoSuave)
        TarjetaValor("💚", "Respeto y empatía", "Reconocer las necesidades, capacidades y diferencias de cada persona.", colores.surface, verde, colores.onSurface, fondoSuave)
        TarjetaValor("🌱", "Solidaridad", "Promover la colaboración para construir una sociedad con menos barreras.", colores.surface, verde, colores.onSurface, fondoSuave)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = fondoSuave)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Cada persona merece oportunidades",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = verde,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Conocer, participar y colaborar son pasos importantes hacia una sociedad más inclusiva.",
                    fontSize = 15.sp,
                    color = verde,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun TarjetaProgramaApi(
    programa: ProgramaDto,
    indice: Int,
    verde: Color,
    fondo: Color,
    colorTitulo: Color,
    colorTexto: Color,
    colorTarjeta: Color
) {
    var expandido by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = imagenesProgramas[indice % imagenesProgramas.size]),
                contentDescription = programa.titulo.orEmpty(),
                modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier.background(fondo, RoundedCornerShape(14.dp)).padding(13.dp)
            ) {
                Text(text = "📚", fontSize = 28.sp)
            }
            Text(
                text = programa.titulo.orEmpty(),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = verde,
                lineHeight = 27.sp
            )
            Text(
                text = programa.categoria.orEmpty(),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colorTitulo
            )
            Text(
                text = programa.descripcion.orEmpty(),
                fontSize = 15.sp,
                color = colorTexto,
                lineHeight = 23.sp
            )
            AnimatedVisibility(visible = expandido, enter = fadeIn(), exit = fadeOut()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Categoría: ${programa.categoria.orEmpty()}", fontWeight = FontWeight.Bold, color = verde)
                    TextoPunto("Información cargada desde el servicio ms-contenidos.", verde, colorTexto)
                }
            }
            Button(
                onClick = { expandido = !expandido },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = verde,
                    contentColor = Color.White
                )
            ) {
                Text(if (expandido) "Ver menos" else "Conocer más")
            }
        }
    }
}

@Composable
private fun TextoPunto(texto: String, colorVerde: Color, colorTexto: Color) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "•", color = colorVerde, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = texto, modifier = Modifier.weight(1f), fontSize = 14.sp, color = colorTexto, lineHeight = 21.sp)
    }
}

@Composable
private fun TarjetaValor(
    simbolo: String,
    titulo: String,
    descripcion: String,
    colorTarjeta: Color,
    colorTitulo: Color,
    colorTexto: Color,
    colorIcono: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.background(colorIcono, RoundedCornerShape(12.dp)).padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = simbolo, fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(text = titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorTitulo)
                Text(text = descripcion, fontSize = 14.sp, color = colorTexto, lineHeight = 20.sp)
            }
        }
    }
}
