package com.ppbuas.prelovika.data.model

data class Percakapan(
    val id: String = "",
    val barangId: String = "",
    val judulBarang: String = "",
    val penjualId: String = "",
    val pembeliId: String = "",
    val namaPenjual: String = "",
    val namaPembeli: String = "",
    // Berisi penjualId dan pembeliId. Dipakai aturan keamanan Firestore.
    val pesertaIds: List<String> = emptyList(),
    val pesanTerakhir: String = "",
    val waktuPesanTerakhir: Long = 0L
) {
    companion object {
        // Satu pasangan barang dan pembeli selalu menghasilkan id yang sama,
        // sehingga tidak pernah ada percakapan ganda.
        fun buatId(barangId: String, pembeliId: String): String = "${barangId}_$pembeliId"
    }
}
