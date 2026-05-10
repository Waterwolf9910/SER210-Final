package com.ser210.finalproject.utils

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview

const val width = 384
const val height = 824
const val dpi = 450

@Preview(name = "Light", showSystemUi = true, widthDp = width, heightDp = height, device = "spec:width=${width}dp,height=${height}dp,dpi=${dpi},isRound=false,orientation=portrait,cutout=tall,navigation=buttons")
@Preview(name = "Dark", showSystemUi = true, widthDp = width, heightDp = height, device = "spec:width=${width}dp,height=${height}dp,dpi=${dpi},isRound=false,orientation=portrait,cutout=tall,navigation=buttons", uiMode = UI_MODE_NIGHT_YES)
annotation class PreviewApp()

@Preview(name = "Light", showSystemUi = false, widthDp = width, heightDp = height, device = "spec:width=${width}dp,height=${height}dp,dpi=${dpi},isRound=false,orientation=portrait,cutout=tall,navigation=buttons")
@Preview(name = "Dark", showSystemUi = false, widthDp = width, heightDp = height, device = "spec:width=${width}dp,height=${height}dp,dpi=${dpi},isRound=false,orientation=portrait,cutout=tall,navigation=buttons", uiMode = UI_MODE_NIGHT_YES)
annotation class PreviewAppNoUI