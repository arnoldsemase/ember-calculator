package dev.arnoldsemase.calculator.ui.ember

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
internal fun ModuleIcon(kind: String, color: Color) {
    Canvas(Modifier.size(32.dp)) {
        val s = size.width / 32f
        fun pt(x: Int, y: Int) = Offset(x*s, y*s)
        fun line(x: Int, y: Int, a: Int, b: Int) = drawLine(color, pt(x,y), pt(a,b), 2.1f*s, StrokeCap.Round)
        fun rect(x: Int, y: Int, w: Int, h: Int) = drawRoundRect(color, pt(x,y), Size(w*s,h*s), CornerRadius(3*s), style = Stroke(2.1f*s))
        fun dot(x: Int,y: Int) = drawCircle(color, 1.4f*s, pt(x,y))
        when(kind) {
            "01" -> { rect(6,3,20,26); rect(10,7,12,5); for (y in listOf(17,23)) for(x in listOf(11,16,21)) dot(x,y) }
            "02" -> { rect(3,3,11,11); rect(18,18,11,11); line(8,14,8,23); line(8,23,18,23); line(19,8,27,8); line(27,8,27,14) }
            "03" -> { line(4,12,4,4); line(4,4,12,4); line(20,4,28,4); line(28,4,28,12); line(28,20,28,28); line(28,28,20,28); line(12,28,4,28); line(4,28,4,20); line(8,16,24,16) }
            "04" -> { rect(5,5,22,25); line(11,2,11,8); line(21,2,21,8); line(10,13,22,13); line(10,18,22,18); line(10,23,18,23) }
            "05" -> { rect(8,8,16,16); rect(12,12,8,8); for (n in listOf(11,16,21)) { line(n,3,n,8); line(n,24,n,29); line(3,n,8,n); line(24,n,29,n) } }
            else -> { rect(5,12,22,17); line(3,12,7,4); line(7,4,25,4); line(25,4,29,12); line(3,12,29,12); rect(13,19,6,10); line(10,4,9,12); line(16,4,16,12); line(22,4,23,12) }
        }
    }
}
