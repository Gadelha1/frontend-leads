package br.com.semesperanca.frontendleads.presentation.sensors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.semesperanca.frontendleads.presentation.ui.AppColors
import br.com.semesperanca.frontendleads.presentation.ui.SubHeader
import br.com.semesperanca.frontendleads.presentation.ui.form.DynamicForm
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SensorDetailScreen(
    deviceId: String,
    initialPropertyId: String? = null,
    initialPropertyTitle: String? = null,
    onBack: () -> Unit,
) {
    val viewModel: SensorDetailViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()
    val values =
        remember(deviceId, initialPropertyId) {
            mutableStateMapOf<String, String>().apply { putAll(sensorAssociationDefaults(initialPropertyId)) }
        }

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Gray50)) {
        SubHeader(title = "Sensor $deviceId", onBack = onBack)

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(text = "Dispositivo", color = AppColors.Gray500, fontSize = 12.sp)
            Text(
                text = deviceId,
                color = AppColors.Gray900,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text =
                    if (initialPropertyId.isNullOrBlank()) {
                        "Sem vínculo com imóvel"
                    } else {
                        "Vinculado a ${initialPropertyTitle ?: "imóvel selecionado"}"
                    },
                color = if (initialPropertyId.isNullOrBlank()) AppColors.Gray500 else AppColors.Emerald700,
                fontSize = 13.sp,
            )
        }

        DynamicForm(
            sections = sensorAssociationSections(state.properties),
            values = values,
            onValueChange = { key, value -> values[key] = value },
            onSubmit = { viewModel.associate(values["propertyId"].orEmpty(), deviceId) },
            onClear = { values.clear() },
            modifier = Modifier.weight(1f),
            submitLabel = "Associar",
            isLoading = state.isSubmitting,
            errorMessage = state.error,
        )
    }

    state.success?.let { success ->
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages() },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearMessages()
                        onBack()
                    },
                ) {
                    Text(
                        text = "Concluir",
                        color = AppColors.Emerald600,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            title = { Text(text = "Associação registrada", color = AppColors.Gray900, fontSize = 18.sp) },
            text = {
                Text(
                    text = "Sensor ${success.deviceId} associado ao imóvel ${success.propertyTitle}.",
                    color = AppColors.Gray600,
                    fontSize = 14.sp,
                )
            },
            containerColor = AppColors.White,
        )
    }
}
