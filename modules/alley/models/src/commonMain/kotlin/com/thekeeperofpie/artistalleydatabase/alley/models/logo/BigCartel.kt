package com.thekeeperofpie.artistalleydatabase.alley.models.logo

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.unit.dp
import com.thekeeperofpie.artistalleydatabase.icons.materialPath

internal val BigCartel = ImageVector.Builder(
    name = "Big Cartel",
    defaultWidth = 24.dp,
    defaultHeight = (190.228 / 149.995 * 24).dp,
    viewportWidth = 39.686f,
    viewportHeight = 50.331f
).apply {
    group(
        translationX = -96.371f,
        translationY = -53.662f,
    ) {
        materialPath(
            fillAlpha = 1.0f,
            strokeAlpha = 1.0f,
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(109.897f, 100.133f)
            curveToRelative(-3.2750f, -2.1110f, -6.4750f, -4.2650f, -7.1120f, -4.7870f)
            curveToRelative(-2.3720f, -1.9410f, -4.7970f, -5.9930f, -5.7660f, -9.6330f)
            curveToRelative(-0.3870f, -1.4540f, -0.4590f, -3.6780f, -0.5470f, -16.8630f)
            lineToRelative(-0.1f, -15.188f)
            lineToRelative(0.636f, 0.417f)
            curveToRelative(4.4830f, 2.9370f, 19.0520f, 12.10f, 19.240f, 12.10f)
            curveToRelative(0.1370f, 00f, 4.6280f, -2.7890f, 9.980f, -6.1970f)
            lineToRelative(9.73f, -6.197f)
            lineToRelative(0.08f, 4.279f)
            curveToRelative(0.0890f, 4.730f, -0.1020f, 5.8190f, -1.1990f, 6.8270f)
            curveToRelative(-0.4030f, 0.3710f, -4.3640f, 2.9720f, -8.8030f, 5.7790f)
            curveToRelative(-4.4380f, 2.8070f, -8.340f, 5.3490f, -8.670f, 5.6480f)
            curveToRelative(-0.7570f, 0.6880f, -1.1850f, 2.1030f, -1.0730f, 3.5530f)
            lineToRelative(0.086f, 1.125f)
            lineToRelative(9.79f, -6.229f)
            lineToRelative(9.789f, -6.23f)
            lineToRelative(0.07f, 6.681f)
            curveToRelative(0.0810f, 7.5960f, -0.2120f, 10.1240f, -1.5490f, 13.3340f)
            curveToRelative(-10f, 2.4020f, -3.0180f, 5.3120f, -4.6080f, 6.6470f)
            curveToRelative(-1.5250f, 1.280f, -13.280f, 8.8220f, -13.7050f, 8.7940f)
            curveToRelative(-0.1740f, -0.0120f, -2.9950f, -1.750f, -6.270f, -3.860f)
            close()
        }
    }
}.build()
