package com.kelompok.digitalsafe.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"

    const val MATERI = "materi"
    const val MATERI_DETAIL = "materi_detail/{id}"
    const val MATERI_ADD = "materi_add"
    fun materiDetail(id: String) = "materi_detail/$id"

    const val KUIS = "kuis"
    const val KUIS_KERJA = "kuis_kerja/{id}"
    const val KUIS_RIWAYAT = "kuis_riwayat"
    fun kuisKerja(id: String) = "kuis_kerja/$id"

    const val BOOKMARK = "bookmark"

    const val CEK = "cek_keamanan"
    const val CEK_RIWAYAT = "cek_riwayat"

    const val PROFIL = "profil"

    // Rute yang menampilkan bottom bar
    val bottomRoutes = listOf(HOME, MATERI, KUIS, BOOKMARK, CEK)
}
