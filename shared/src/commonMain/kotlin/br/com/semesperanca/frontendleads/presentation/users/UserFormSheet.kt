package br.com.semesperanca.frontendleads.presentation.users

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.presentation.ui.ModalSheet
import br.com.semesperanca.frontendleads.presentation.ui.SubHeader
import br.com.semesperanca.frontendleads.presentation.ui.form.DynamicForm

@Composable
fun UserFormSheet(
    onDismiss: () -> Unit,
    onSave: (UserUi, String) -> Unit,
    branchOffices: List<BranchOfficeDto> = emptyList(),
    agencies: List<RealEstateAgencyDto> = emptyList(),
) {
    val values = remember {
        mutableStateMapOf<String, String>().apply { putAll(userFormDefaults()) }
    }
    var error by remember { mutableStateOf<String?>(null) }

    ModalSheet(onDismiss = onDismiss) {
        SubHeader(title = "Novo Usuário", onBack = onDismiss)
        Spacer(modifier = Modifier.height(4.dp))

        DynamicForm(
            sections = userFormSections(userFormRole(values), branchOffices, agencies),
            values = values,
            onValueChange = { key, value ->
                values[key] = value
                error = null
            },
            onSubmit = {
                error = validateUserForm(values)
                if (error == null) {
                    onSave(toUser(values), toUserPassword(values))
                }
            },
            onClear = {
                values.clear()
                values.putAll(userFormDefaults())
                error = null
            },
            errorMessage = error,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp),
        )
    }
}
