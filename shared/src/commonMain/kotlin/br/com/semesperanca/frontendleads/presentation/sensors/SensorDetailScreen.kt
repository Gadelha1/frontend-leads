package br.com.semesperanca.frontendleads.presentation.sensors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.semesperanca.frontendleads.presentation.ui.AppColors
import br.com.semesperanca.frontendleads.presentation.ui.Formatters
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

    DisposableEffect(deviceId) {
        viewModel.startAutoRefresh(deviceId)
        onDispose { viewModel.stopAutoRefresh() }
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

        LatestReadingCard(
            state = state,
            onRefresh = { viewModel.refreshMetrics(deviceId) },
        )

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

@Composable
private fun LatestReadingCard(
    state: SensorDetailUiState,
    onRefresh: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppColors.White)
                .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Última leitura",
                color = AppColors.Gray900,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            TextButton(
                onClick = onRefresh,
                enabled = !state.isLoadingReading,
            ) {
                Text(
                    text = if (state.isLoadingReading) "Atualizando..." else "Atualizar",
                    color = if (state.isLoadingReading) AppColors.Gray400 else AppColors.Emerald600,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))

        val reading = state.reading
        when {
            reading == null && state.isLoadingReading ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = AppColors.Emerald600,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(text = "Carregando métricas...", color = AppColors.Gray500, fontSize = 13.sp)
                }

            reading == null && state.metricsError != null -> {
                Text(text = state.metricsError, color = AppColors.Red500, fontSize = 13.sp)
                TextButton(onClick = onRefresh) {
                    Text(text = "Tentar novamente", color = AppColors.Emerald600, fontSize = 13.sp)
                }
            }

            reading == null ->
                Text(
                    text = "Nenhuma métrica recebida para este sensor.",
                    color = AppColors.Gray500,
                    fontSize = 13.sp,
                )

            else -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricValue(
                        label = "Temperatura",
                        value = Formatters.formatMetric(reading.temperature, "°C"),
                        modifier = Modifier.weight(1f),
                    )
                    MetricValue(
                        label = "Umidade",
                        value = Formatters.formatMetric(reading.humidity, "%"),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricValue(
                        label = "Luminosidade",
                        value = Formatters.formatMetric(reading.luminosity, "lx", decimals = 0),
                        modifier = Modifier.weight(1f),
                    )
                    MetricValue(
                        label = "Bateria",
                        value = reading.batteryLevel?.let { "$it %" } ?: "—",
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text =
                        "Registrado em ${Formatters.formatRecordedAt(reading.recordedAt)} · " +
                            if (reading.isValid) "Leitura válida" else "Leitura inválida",
                    color = AppColors.Gray400,
                    fontSize = 12.sp,
                )
                state.metricsError?.let { message ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = message, color = AppColors.Red500, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun MetricValue(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(text = label, color = AppColors.Gray500, fontSize = 11.sp)
        Text(
            text = value,
            color = AppColors.Gray900,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
