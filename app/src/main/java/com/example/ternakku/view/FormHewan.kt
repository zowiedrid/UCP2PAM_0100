package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.ui.theme.TernakKuTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormHewan(
    uiStateHewan: UIStateHewan,
    onValueChange: (DetailHewan) -> Unit,
    onSubmitClick: () -> Unit,
    submitLabel: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    val detail = uiStateHewan.detailHewan
    val presetJenis = listOf("Sapi", "Kambing", "Domba", "Ayam", "Kerbau")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!errorMessage.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Text(
                    text = errorMessage,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        OutlinedTextField(
            value = detail.nama,
            onValueChange = { onValueChange(detail.copy(nama = it)) },
            label = { Text("Nama Hewan *") },
            placeholder = { Text("Contoh: Sapi Limosin") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.jenis,
            onValueChange = { onValueChange(detail.copy(jenis = it)) },
            label = { Text("Jenis Hewan *") },
            placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            presetJenis.forEach { jenis ->
                FilterChip(
                    selected = detail.jenis.equals(jenis, ignoreCase = true),
                    onClick = { onValueChange(detail.copy(jenis = jenis)) },
                    label = { Text(jenis) }
                )
            }
        }

        OutlinedTextField(
            value = detail.harga,
            onValueChange = { input ->
                val digitsOnly = input.filter { it.isDigit() }
                onValueChange(detail.copy(harga = digitsOnly))
            },
            label = { Text("Harga (Rupiah) *") },
            prefix = { Text("Rp ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detail.tanggalLahir,
            onValueChange = { onValueChange(detail.copy(tanggalLahir = it)) },
            label = { Text("Tanggal Lahir (Opsional)") },
            placeholder = { Text("YYYY-MM-DD") },
            supportingText = { Text("Format: YYYY-MM-DD") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Status Ketersediaan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = detail.status == "tersedia",
                    onClick = { onValueChange(detail.copy(status = "tersedia")) },
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = detail.status == "terjual",
                    onClick = { onValueChange(detail.copy(status = "terjual")) },
                    label = { Text("Terjual") }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSubmitClick,
            enabled = uiStateHewan.isEntryValid && !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(submitLabel)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FormHewanPreview() {
    TernakKuTheme {
        FormHewan(
            uiStateHewan = UIStateHewan(
                detailHewan = DetailHewan(
                    nama = "Sapi Limosin",
                    jenis = "Sapi",
                    harga = "25000000",
                    tanggalLahir = "2024-05-10",
                    status = "tersedia"
                ),
                isEntryValid = true
            ),
            onValueChange = {},
            onSubmitClick = {},
            submitLabel = "Simpan",
            isSubmitting = false,
            errorMessage = null
        )
    }
}
