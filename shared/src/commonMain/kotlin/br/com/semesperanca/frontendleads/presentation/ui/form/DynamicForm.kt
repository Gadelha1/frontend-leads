package br.com.semesperanca.frontendleads.presentation.ui.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.semesperanca.frontendleads.presentation.ui.AppColors

@Composable
fun DynamicForm(
    sections: List<FormSection>,
    values: Map<String, String>,
    onValueChange: (key: String, value: String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    submitLabel: String = "Gravar",
    loadingLabel: String = "Gravando...",
    isLoading: Boolean = false,
    errorMessage: String? = null,
    showClear: Boolean = true,
    secondaryLabel: String? = null,
    onSecondary: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            errorMessage?.let {
                Text(
                    text = it,
                    color = AppColors.Red500,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }

            ReusableForm(
                sections = sections,
                values = values,
                onValueChange = onValueChange,
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        FormActions(
            onSave = onSubmit,
            onClear = onClear,
            saveLabel = submitLabel,
            loadingLabel = loadingLabel,
            isLoading = isLoading,
            showClear = showClear,
            secondaryLabel = secondaryLabel,
            onSecondary = onSecondary,
        )
    }
}
