package com.example.corpaliv

import com.example.corpaliv.ui.viewmodel.AdminViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminViewModelTest {

    private val viewModel = AdminViewModel()

    @Test
    fun `estados siguientes desde recibida`() {
        assertEquals(
            listOf("EN_REVISION", "DESCARTADO"),
            viewModel.estadosSiguientes("RECIBIDA")
        )
    }

    @Test
    fun `estados siguientes desde en revision`() {
        assertEquals(
            listOf("ACEPTADA", "DESCARTADO"),
            viewModel.estadosSiguientes("EN_REVISION")
        )
    }

    @Test
    fun `estados finales no tienen transiciones`() {
        assertTrue(viewModel.estadosSiguientes("ACEPTADA").isEmpty())
        assertTrue(viewModel.estadosSiguientes("DESCARTADO").isEmpty())
        assertTrue(viewModel.estadosSiguientes(null).isEmpty())
    }
}
