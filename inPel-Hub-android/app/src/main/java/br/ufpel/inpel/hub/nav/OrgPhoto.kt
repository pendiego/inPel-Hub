package br.ufpel.inpel.hub.nav

import android.net.Uri
import androidx.annotation.DrawableRes

sealed interface OrgPhoto {
    data class Res(@param:DrawableRes val id: Int) : OrgPhoto

    data class Picked(val uri: Uri) : OrgPhoto
}
