package br.com.semesperanca.frontendleads.presentation.sensors

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.semesperanca.frontendleads.presentation.ui.AppColors
import br.com.semesperanca.frontendleads.presentation.ui.Pill
import br.com.semesperanca.frontendleads.presentation.ui.SearchField
import br.com.semesperanca.frontendleads.resources.Res
import br.com.semesperanca.frontendleads.resources.delete
import br.com.semesperanca.frontendleads.resources.edit
import br.com.semesperanca.frontendleads.resources.sensors
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SensorsScreen(onSensorClick: (SensorListItem) -> Unit = {}) {
    val viewModel: SensorsViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()
    var sensorToDeactivate by remember { mutableStateOf<SensorListItem?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        SearchField(
            query = state.searchQuery,
            onQueryChange = viewModel::onSearchChange,
            placeholder = "Buscar por sensor, nome ou imóvel...",
        )

        state.error?.let { error ->
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(text = error, color = AppColors.Red500, fontSize = 13.sp)
                TextButton(onClick = viewModel::clearMessages) {
                    Text(text = "Fechar", color = AppColors.Emerald600, fontSize = 13.sp)
                }
            }
        }

        state.successMessage?.let { message ->
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(text = message, color = AppColors.Emerald700, fontSize = 13.sp)
                TextButton(onClick = viewModel::clearMessages) {
                    Text(text = "Fechar", color = AppColors.Emerald600, fontSize = 13.sp)
                }
            }
        }

        when {
            state.isLoading && state.sensors.isEmpty() ->
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(color = AppColors.Emerald600)
                }

            state.displaySensors.isEmpty() -> SensorsEmptyState()

            else ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.displaySensors) { sensor ->
                        SensorCard(
                            sensor = sensor,
                            isUpdating = state.updatingDeviceId == sensor.deviceId,
                            onOpen = { onSensorClick(sensor) },
                            onActivate = { viewModel.setSensorActive(sensor, active = true) },
                            onDeactivate = { sensorToDeactivate = sensor },
                        )
                    }
                }
        }
    }

    sensorToDeactivate?.let { sensor ->
        AlertDialog(
            onDismissRequest = { sensorToDeactivate = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        sensorToDeactivate = null
                        viewModel.setSensorActive(sensor, active = false)
                    },
                ) {
                    Text(
                        text = "Desativar",
                        color = AppColors.Red500,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { sensorToDeactivate = null }) {
                    Text(text = "Cancelar", color = AppColors.Gray600)
                }
            },
            title = { Text(text = "Desativar sensor", color = AppColors.Gray900, fontSize = 18.sp) },
            text = {
                Text(
                    text =
                        "O sensor ${sensor.displayName} ficará inativo, não poderá ser associado e " +
                            "aparecerá em cinza na lista. Deseja continuar?",
                    color = AppColors.Gray600,
                    fontSize = 14.sp,
                )
            },
            containerColor = AppColors.White,
        )
    }
}

@Composable
private fun SensorCard(
    sensor: SensorListItem,
    isUpdating: Boolean,
    onOpen: () -> Unit,
    onActivate: () -> Unit,
    onDeactivate: () -> Unit,
) {
    val inactive = !sensor.active
    val hasLabel = !sensor.label.isNullOrBlank()

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (inactive) AppColors.Gray100 else AppColors.White)
                .then(if (inactive) Modifier else Modifier.clickable { onOpen() })
                .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = sensor.displayName,
                color = if (inactive) AppColors.Gray500 else AppColors.Gray900,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (hasLabel) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = sensor.deviceId,
                    color = AppColors.Gray400,
                    fontSize = 12.sp,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text =
                    when {
                        inactive -> "Sensor inativo · use Ativar para voltar a associar"
                        sensor.isBound -> "Imóvel: ${sensor.propertyTitle ?: "vincular novamente"}"
                        else -> "Disponível para associação"
                    },
                color = if (inactive) AppColors.Gray400 else AppColors.Gray500,
                fontSize = 13.sp,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Pill(
                text =
                    when {
                        inactive -> "Inativo"
                        sensor.isBound -> "Vinculado"
                        else -> "Sem vínculo"
                    },
                backgroundColor =
                    when {
                        inactive -> AppColors.Gray400
                        sensor.isBound -> AppColors.Emerald600
                        else -> AppColors.Gray400
                    },
                textColor = if (inactive) AppColors.Gray700 else AppColors.White,
            )
            if (inactive) {
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = onActivate,
                    enabled = !isUpdating,
                ) {
                    Text(
                        text = if (isUpdating) "Ativando..." else "Ativar",
                        color = if (isUpdating) AppColors.Gray400 else AppColors.Emerald600,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            } else {
                Row {
                    IconButton(
                        onClick = onOpen,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.edit),
                            contentDescription = "Editar sensor",
                            tint = AppColors.Emerald600,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onDeactivate,
                        enabled = !isUpdating,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.delete),
                            contentDescription = "Desativar sensor",
                            tint = if (isUpdating) AppColors.Gray300 else AppColors.Red400,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SensorsEmptyState() {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.sensors),
            contentDescription = null,
            tint = AppColors.Gray300,
            modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Nenhum sensor encontrado",
            color = AppColors.Gray400,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}
