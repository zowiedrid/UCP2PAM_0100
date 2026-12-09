package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.NumberFormat
import java.util.Locale

@Serializable
data class DataHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

@Serializable
data class HewanListResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: List<DataHewan> = emptyList()
)

@Serializable
data class HewanSingleResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: DataHewan? = null
)

@Serializable
data class DeleteResponse(
    val success: Boolean = false,
    val message: String = ""
)

data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false
)

fun DetailHewan.toHewanRequest(): HewanRequest = HewanRequest(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.trim().ifBlank { null },
    harga = harga.trim().toIntOrNull() ?: 0,
    status = status
)

fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)

fun DataHewan.toUIStateHewan(isEntryValid: Boolean = false): UIStateHewan = UIStateHewan(
    detailHewan = this.toDetailHewan(),
    isEntryValid = isEntryValid
)

fun formatRupiah(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}
