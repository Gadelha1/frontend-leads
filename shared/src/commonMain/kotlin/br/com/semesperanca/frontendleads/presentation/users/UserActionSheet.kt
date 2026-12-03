package br.com.semesperanca.frontendleads.presentation.users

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
import br.com.semesperanca.frontendleads.resources.archive
import br.com.semesperanca.frontendleads.resources.delete
import br.com.semesperanca.frontendleads.resources.edit
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun UserActionSheet(
    isOpen: Boolean,
    onClose: () -> Unit,
    user: UserUi?,
    canEdit: Boolean,
    canToggle: Boolean,
    canDelete: Boolean,
    canResetPassword: Boolean,
    onEdit: (String) -> Unit,
    onToggleActive: (String) -> Unit,
    onResetPassword: (String) -> Unit,
    onDelete: (String) -> Unit,
) {
    if (!isOpen || user == null) return

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(AppColors.Black50)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onClose() },
    ) {
        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(AppColors.White)
                    .padding(bottom = 8.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .padding(vertical = 8.dp)
                        .align(Alignment.CenterHorizontally)
                        .size(width = 32.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(AppColors.Gray300),
            )

            if (canEdit) {
                ActionSheetItem(
                    icon = Res.drawable.edit,
                    iconTint = AppColors.Emerald600,
                    label = "Editar usuário",
                ) {
                    onEdit(user.id)
                    onClose()
                }
            }

            if (canToggle) {
                ActionSheetItem(
                    icon = Res.drawable.archive,
                    iconTint = AppColors.Gray500,
                    label = if (user.active) "Desativar usuário" else "Ativar usuário",
                ) {
                    onToggleActive(user.id)
                    onClose()
                }
            }

            if (canResetPassword && user.role != UserRole.BRANCH_OWNER) {
                ActionSheetItem(
                    icon = Res.drawable.edit,
                    iconTint = AppColors.Gray500,
                    label = "Redefinir senha",
                ) {
                    onResetPassword(user.id)
                    onClose()
                }
            }

            if (canDelete) {
                ActionSheetItem(
                    icon = Res.drawable.delete,
                    iconTint = AppColors.Red600,
                    label = "Apagar usuário",
                ) {
                    onDelete(user.id)
                    onClose()
                }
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
        modifier =
            Modifier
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
        Spacer(modifier = Modifier.size(16.dp))
        Text(text = label, color = AppColors.Gray900, fontSize = 14.sp)
    }
}
