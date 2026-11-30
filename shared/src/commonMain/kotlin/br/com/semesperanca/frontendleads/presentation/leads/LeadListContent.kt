package br.com.semesperanca.frontendleads.presentation.leads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.semesperanca.frontendleads.presentation.ui.AddButton
import br.com.semesperanca.frontendleads.presentation.ui.AppColors
import br.com.semesperanca.frontendleads.presentation.ui.LeadSkeletonList
import br.com.semesperanca.frontendleads.resources.Res
import br.com.semesperanca.frontendleads.resources.inbox
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoxScope.LeadListContent(
    state: LeadsUiState,
    onNewDismissed: (String) -> Unit,
    onLeadPress: (LeadUi) -> Unit,
    onLeadLongPress: (LeadUi) -> Unit,
    onEditLead: (LeadUi) -> Unit,
    onDeleteLead: (String) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onCreate: () -> Unit,
) {
    when {
        state.isLoading && state.displayLeads.isEmpty() -> {
            LeadSkeletonList()
        }
        state.error != null && state.displayLeads.isEmpty() -> {
            ErrorView(
                message = state.error,
                onRetry = onRetry,
            )
        }
        state.displayLeads.isEmpty() -> {
            EmptyView(filter = state.activeFilter)
        }
        else -> {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                LeadList(
                    leads = state.displayLeads,
                    isLoadingMore = state.isLoadingMore,
                    dismissedNewIds = state.dismissedNewIds,
                    onNewDismissed = onNewDismissed,
                    onLeadPress = onLeadPress,
                    onLeadLongPress = onLeadLongPress,
                    onEditLead = onEditLead,
                    onDeleteLead = onDeleteLead,
                    onLoadMore = onLoadMore,
                )
            }
        }
    }

    AddButton(
        onClick = onCreate,
        contentDescription = "Novo Lead",
        modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
    )
}

@Composable
private fun LeadList(
    leads: List<LeadUi>,
    isLoadingMore: Boolean,
    dismissedNewIds: Set<String>,
    onNewDismissed: (String) -> Unit,
    onLeadPress: (LeadUi) -> Unit,
    onLeadLongPress: (LeadUi) -> Unit,
    onEditLead: (LeadUi) -> Unit,
    onDeleteLead: (String) -> Unit,
    onLoadMore: () -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .collect { lastVisible ->
                val total = listState.layoutInfo.totalItemsCount
                if (lastVisible >= total - 4) onLoadMore()
            }
    }

    LaunchedEffect(listState) {
        var previouslyVisible = emptySet<String>()
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? String }.toSet()
        }.collect { visible ->
            val newlyHidden = previouslyVisible - visible
            newlyHidden.forEach(onNewDismissed)
            previouslyVisible = visible
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(leads, key = { it.id }) { lead ->
            LeadCard(
                lead = lead,
                showNew = lead.isNew && lead.id !in dismissedNewIds,
                onNewDismissed = onNewDismissed,
                onPress = { onLeadPress(lead) },
                onLongPress = { onLeadLongPress(lead) },
                onEdit = { onEditLead(lead) },
                onDelete = { onDeleteLead(lead.id) },
            )
        }
        if (isLoadingMore) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = AppColors.Emerald600,
                        strokeWidth = 3.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorView(message: String?, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message ?: "Erro",
            color = AppColors.Red500,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp),
        )
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Emerald600,
                contentColor = AppColors.White,
            ),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            Text(
                text = "Tentar novamente",
                color = AppColors.White,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun EmptyView(filter: LeadFilter) {
    val isFuture = filter == LeadFilter.FUTUROS
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .padding(top = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(Res.drawable.inbox),
            contentDescription = null,
            tint = AppColors.Gray300,
            modifier = Modifier.padding(bottom = 16.dp).size(32.dp),
        )
        Text(
            text = if (isFuture) "Nenhuma atividade" else "Nenhum lead encontrado",
            color = AppColors.Gray500,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Text(
            text = if (isFuture) {
                "Nenhuma atividade agendada para este filtro."
            } else {
                "Tente ajustar os filtros ou busque por outro termo."
            },
            color = AppColors.Gray400,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}
