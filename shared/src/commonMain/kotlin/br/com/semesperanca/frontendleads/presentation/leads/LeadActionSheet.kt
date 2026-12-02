package br.com.semesperanca.frontendleads.presentation.leads

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.semesperanca.frontendleads.presentation.ui.AppColors
import br.com.semesperanca.frontendleads.resources.Res
import br.com.semesperanca.frontendleads.resources.calendar_month
import br.com.semesperanca.frontendleads.resources.history
import br.com.semesperanca.frontendleads.resources.star
import br.com.semesperanca.frontendleads.resources.swap_horiz
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun LeadActionSheet(
    isOpen: Boolean,
    onClose: () -> Unit,
    lead: LeadUi?,
    onToggleFavorite: (String) -> Unit,
    onArchive: (String) -> Unit,
    onUnarchive: (String) -> Unit,
) {
    if (!isOpen || lead == null) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black50)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClose() },
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(AppColors.White)
                .padding(bottom = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .align(Alignment.CenterHorizontally)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(AppColors.Gray300),
            )
            ActionSheetItem(
                icon = Res.drawable.star,
                iconTint = if (lead.isFavorite) AppColors.Yellow500 else AppColors.Gray500,
                label = if (lead.isFavorite) "Remover dos Favoritos" else "Adicionar aos Favoritos",
            ) {
                onToggleFavorite(lead.id)
                onClose()
            }
            ActionSheetItem(
                icon = Res.drawable.calendar_month,
                iconTint = AppColors.Gray500,
                label = "Adicionar Atividade",
            ) {
                onClose()
            }
            ActionSheetItem(
                icon = Res.drawable.swap_horiz,
                iconTint = AppColors.Gray500,
                label = "Transferir Lead",
            ) {
                onClose()
            }
            ActionSheetItem(
                icon = Res.drawable.history,
                iconTint = if (lead.isArchived) AppColors.Emerald600 else AppColors.Gray500,
                label = if (lead.isArchived) "Desarquivar Lead" else "Arquivar Lead",
            ) {
                if (lead.isArchived) onUnarchive(lead.id) else onArchive(lead.id)
                onClose()
            }
        }
    }
}

@Composable
private fun ActionSheetItem(
    icon: DrawableResource,
    iconTint: Color,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            color = AppColors.Gray900,
            fontSize = 15.sp,
        )
    }
}
