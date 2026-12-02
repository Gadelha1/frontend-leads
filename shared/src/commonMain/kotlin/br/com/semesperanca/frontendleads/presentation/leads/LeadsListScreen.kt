package br.com.semesperanca.frontendleads.presentation.leads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import br.com.semesperanca.frontendleads.presentation.ui.AppColors
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LeadsListScreen(
    onLeadClick: (LeadUi) -> Unit = {},
    onEdit: (LeadUi) -> Unit = {},
    onCreate: () -> Unit = {},
    viewModel: LeadsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Gray50)) {
        LeadListHeader(
            state = state,
            onSearchChange = viewModel::onSearchChange,
            onFilterChange = viewModel::setActiveFilter,
            onRefresh = viewModel::refresh,
            onClearError = viewModel::clearError,
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LeadListContent(
                state = state,
                onNewDismissed = viewModel::dismissNew,
                onLeadPress = { lead ->
                    viewModel.markLeadAsSeen(lead.id)
                    viewModel.dismissNew(lead.id)
                    onLeadClick(lead)
                },
                onLeadLongPress = { lead -> viewModel.openActionSheet(lead.id) },
                onEditLead = onEdit,
                onDeleteLead = viewModel::deleteLead,
                onRetry = { viewModel.fetchLeadsAction() },
                onRefresh = viewModel::refresh,
                onLoadMore = viewModel::loadMore,
                onCreate = onCreate,
            )
        }
    }

    LeadActionSheet(
        isOpen = state.isActionSheetOpen,
        onClose = viewModel::closeActionSheet,
        lead = state.actionSheetLead,
        onToggleFavorite = viewModel::toggleFavorite,
        onArchive = viewModel::archiveLead,
        onUnarchive = viewModel::unarchiveLead,
    )
}
