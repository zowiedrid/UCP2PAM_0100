package com.example.ternakku.uicontroller.route

import com.example.ternakku.R

interface DestinasiNavigasi {
    val route: String
    val titleRes: Int
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.login_title
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = R.string.register_title
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = R.string.home_title
}

object DestinasiEntry : DestinasiNavigasi {
    override val route = "entry_hewan"
    override val titleRes = R.string.entry_title
}

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_hewan"
    override val titleRes = R.string.detail_title
    const val itemIdArg = "hewanId"
    val routeWithArgs = "$route/{$itemIdArg}"
}

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit_hewan"
    override val titleRes = R.string.edit_title
    const val itemIdArg = "hewanId"
    val routeWithArgs = "$route/{$itemIdArg}"
}
