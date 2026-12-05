package io.github.usltd.a2p.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

internal object PreferenceShapes {
    val Single = RoundedCornerShape(20.dp)
    val First = RoundedCornerShape(20.dp, 20.dp, 4.dp, 4.dp)
    val Middle = RoundedCornerShape(4.dp)
    val Last = RoundedCornerShape(4.dp, 4.dp, 20.dp, 20.dp)
    val Hero = RoundedCornerShape(28.dp)
    fun resolve(index: Int, count: Int) = when {
        count <= 1 -> Single
        index == 0 -> First
        index == count - 1 -> Last
        else -> Middle
    }
}
