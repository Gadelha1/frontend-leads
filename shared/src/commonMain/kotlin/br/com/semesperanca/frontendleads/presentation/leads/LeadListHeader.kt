package br.com.semesperanca.frontendleads.presentation.leads

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.semesperanca.frontendleads.presentation.ui.AppColors
import br.com.semesperanca.frontendleads.presentation.ui.FilterItem
import br.com.semesperanca.frontendleads.presentation.ui.FilterRow
import br.com.semesperanca.frontendleads.presentation.ui.FilterTitle
import br.com.semesperanca.frontendleads.presentation.ui.SearchField
import br.com.semesperanca.frontendleads.resources.Res
import br.com.semesperanca.frontendleads.resources.archive
import br.com.semesperanca.frontendleads.resources.list
import br.com.semesperanca.frontendleads.resources.schedule
import br.com.semesperanca.frontendleads.resources.star
import org.jetbrains.compose.resources.painterResource

private val FILTER_OPTIONS = listOf(
    FilterItem("Todos", Res.drawable.list),
    FilterItem("Futuros", Res.drawable.schedule),
    FilterItem("Favoritos", Res.drawable.star),
    FilterItem("Arquivados", Res.drawable.archive),
)

private val FILTERS = LeadFilter.entries

@Composable
fun LeadListHeader(
    state: LeadsUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (LeadFilter) -> Unit,
    onRefresh: () -> Unit,
    onClearError: () -> Unit,
) {
    SearchField(
        query = state.searchQuery,
        onQueryChange = onSearchChange,
        placeholder = "Buscar leads...",
    )

    FilterRow(
        items = FILTER_OPTIONS,
        selectedIndex = FILTERS.indexOf(state.activeFilter),
        onSelect = { onFilterChange(FILTERS[it]) },
        itemSize = 48.dp,
        bottomPadding = 12.dp,
    )

    FilterTitle(label = FILTER_OPTIONS[FILTERS.indexOf(state.activeFilter)].label)

    if (state.hasNewLeads && state.activeFilter == LeadFilter.TODOS) {
        NewLeadsBanner(
            count = state.newLeadsCount,
            onClick = onRefresh,
        )
    }

    state.error?.let { errorMessage ->
        if (state.displayLeads.isNotEmpty()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(text = errorMessage, color = AppColors.Red500, fontSize = 13.sp)
                TextButton(onClick = onClearError) {
                    Text(text = "Fechar", color = AppColors.Emerald600, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun NewLeadsBanner(count: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.Emerald50)
            .border(
                width = 1.dp,
                color = AppColors.Emerald200,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            val plural = count != 1
            Text(
                text = "$count novo${if (plural) "s" else ""} lead${if (plural) "s" else ""} disponível${if (plural) "is" else "l"}",
                color = AppColors.Emerald700,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Puxe para atualizar ou toque aqui",
                color = AppColors.Emerald500,
                fontSize = 12.sp,
            )
        }
        Icon(
            painter = painterResource(Res.drawable.list),
            contentDescription = null,
            tint = AppColors.Emerald500,
            modifier = Modifier.size(20.dp),
        )
    }
}
