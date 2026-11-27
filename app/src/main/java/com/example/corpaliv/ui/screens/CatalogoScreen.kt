package com.example.corpaliv.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.R
import com.example.corpaliv.data.remote.HistoriaDto
import com.example.corpaliv.data.remote.ProductoDto
import com.example.corpaliv.ui.viewmodel.CatalogoViewModel
import java.util.Locale

private val VerdeCorpaliv = Color(0xFF176B50)
private val FondoCorpaliv = Color(0xFFF5F7F4)
private val VerdeClaro = Color(0xFFE5F2E9)

private val imagenesHistorias = listOf(
    R.drawable.victoria_historia,
    R.drawable.corpaliv_inclusion,
    R.drawable.educ_inclusiva,
    R.drawable.bienestar
)

@Composable
fun CatalogoScreen(
    modifier: Modifier = Modifier,
    viewModel: CatalogoViewModel = viewModel()
) {
    val colores = MaterialTheme.colorScheme
    val esOscuro = colores.background == Color(0xFF121212)
    val esAltoContraste = colores.background == Color.White &&
            colores.onBackground == Color.Black

    val fondo = when {
        esOscuro -> Color(0xFF121212)
        esAltoContraste -> Color.White
        else -> FondoCorpaliv
    }
    val verde = when {
        esOscuro -> Color(0xFF278A68)
        esAltoContraste -> Color(0xFF003D2B)
        else -> VerdeCorpaliv
    }
    val verdeClaro = when {
        esOscuro -> Color(0xFF263A33)
        esAltoContraste -> Color(0xFFE8F3EE)
        else -> VerdeClaro
    }
    val textoPrincipal = colores.onSurface
    val textoSecundario = when {
        esOscuro -> Color(0xFFD0D0D0)
        esAltoContraste -> Color.Black
        else -> colores.onSurfaceVariant
    }
    val colorTarjeta = colores.surface
    val colorTextoBoton = Color.White

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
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
                    text = "El impacto de incluir",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 33.sp
                )
                Text(
                    text = "Conoce cómo la inclusión, las oportunidades " +
                            "y la colaboración pueden contribuir a una " +
                            "sociedad más accesible.",
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 23.sp
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Cada oportunidad importa",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = verde
            )
            Text(
                text = "La inclusión se construye creando oportunidades " +
                        "de participación, desarrollo y colaboración. " +
                        "Cada historia nos recuerda el valor del apoyo y " +
                        "del trabajo conjunto.",
                style = MaterialTheme.typography.bodyMedium,
                color = textoSecundario,
                lineHeight = 22.sp
            )
        }

        Text(
            text = "Historias de impacto",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = verde
        )

        when {
            viewModel.cargando -> {
                Text(
                    text = "Cargando historias desde la API...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textoSecundario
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

            viewModel.historias.isEmpty() -> {
                Text(
                    text = "No hay historias disponibles.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textoSecundario
                )
            }

            else -> {
                viewModel.historias.forEach { historia ->
                    TarjetaHistoriaApi(
                        historia = historia,
                        verde = verde,
                        verdeClaro = verdeClaro,
                        textoPrincipal = textoPrincipal,
                        textoSecundario = textoSecundario,
                        colorTarjeta = colorTarjeta,
                        esOscuro = esOscuro
                    )
                }
            }
        }

        Text(
            text = "¿Qué podemos promover?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = verde
        )

        TarjetaImpacto(
            simbolo = "🤝",
            titulo = "Inclusión y participación",
            descripcion = "Promover espacios accesibles donde las personas " +
                    "puedan participar y desarrollar sus capacidades.",
            colorTarjeta = colorTarjeta,
            colorIcono = verdeClaro,
            colorTitulo = textoPrincipal,
            colorTexto = textoSecundario
        )
        TarjetaImpacto(
            simbolo = "🌱",
            titulo = "Desarrollo de habilidades",
            descripcion = "Apoyar oportunidades de aprendizaje, autonomía " +
                    "y crecimiento personal.",
            colorTarjeta = colorTarjeta,
            colorIcono = verdeClaro,
            colorTitulo = textoPrincipal,
            colorTexto = textoSecundario
        )
        TarjetaImpacto(
            simbolo = "🏢",
            titulo = "Colaboración con empresas",
            descripcion = "Impulsar alianzas e iniciativas de responsabilidad " +
                    "social que contribuyan a una sociedad más inclusiva.",
            colorTarjeta = colorTarjeta,
            colorIcono = verdeClaro,
            colorTitulo = textoPrincipal,
            colorTexto = textoSecundario
        )

        Text(
            text = "Productos del catálogo",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = verde
        )

        when {
            viewModel.productos.isEmpty() -> {
                Text(
                    text = "No hay productos disponibles.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textoSecundario
                )
            }

            else -> {
                viewModel.productos.forEach { producto ->
                    TarjetaProductoApi(
                        producto = producto,
                        verde = verde,
                        colorTarjeta = colorTarjeta,
                        textoPrincipal = textoPrincipal,
                        textoSecundario = textoSecundario
                    )
                }
            }
        }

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
                    text = "El cambio también comienza contigo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = verde
                )
                Text(
                    text = "Infórmate sobre los programas y descubre " +
                            "maneras de aportar a esta iniciativa.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textoPrincipal
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun TarjetaHistoriaApi(
    historia: HistoriaDto,
    verde: Color,
    verdeClaro: Color,
    textoPrincipal: Color,
    textoSecundario: Color,
    colorTarjeta: Color,
    esOscuro: Boolean
) {
    var expandida by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(
                    id = imagenesHistorias[(historia.id % imagenesHistorias.size).toInt()]
                ),
                contentDescription = historia.titulo.orEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Text(
                text = "💚 Una historia de impacto",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = verde
            )
            Text(
                text = historia.titulo.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = textoPrincipal
            )
            Text(
                text = historia.persona.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = textoSecundario
            )
            Text(
                text = historia.descripcion.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = textoPrincipal,
                lineHeight = 22.sp
            )
            AnimatedVisibility(visible = expandida) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(verdeClaro, RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Fecha: ${historia.fecha.orEmpty()}",
                            color = if (esOscuro) Color(0xFFE0F2E9) else verde,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
            Button(
                onClick = { expandida = !expandida },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = verde,
                    contentColor = Color.White
                )
            ) {
                Text(if (expandida) "Leer menos" else "Conocer su historia")
            }
        }
    }
}

@Composable
private fun TarjetaProductoApi(
    producto: ProductoDto,
    verde: Color,
    colorTarjeta: Color,
    textoPrincipal: Color,
    textoSecundario: Color
) {
    val precio = String.format(Locale.getDefault(), "%,.0f", producto.precio)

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
                text = "🛍️ ${producto.nombre.orEmpty()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = verde
            )
            Text(
                text = producto.categoria.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = textoSecundario
            )
            Text(
                text = producto.descripcion.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = textoPrincipal
            )
            Text(
                text = "Precio: \$$precio",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = verde
            )
        }
    }
}

@Composable
private fun TarjetaImpacto(
    simbolo: String,
    titulo: String,
    descripcion: String,
    colorTarjeta: Color,
    colorIcono: Color,
    colorTitulo: Color,
    colorTexto: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorTarjeta),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(colorIcono, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = simbolo, fontSize = 24.sp)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorTitulo
                )
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorTexto,
                    lineHeight = 21.sp
                )
            }
        }
    }
}
