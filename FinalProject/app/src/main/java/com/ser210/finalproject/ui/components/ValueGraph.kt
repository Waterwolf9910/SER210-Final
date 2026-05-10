package com.ser210.finalproject.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.ser210.finalproject.data.misc.Transaction

@Composable
fun ValueGraphComponent(transactions: List<Transaction>, modifier: Modifier = Modifier) {
    if (transactions.size < 2) return
    val sorted = transactions.sortedBy { it.date }
    var running = 0.0
    val points = sorted.map { running += it.amount; running }
    val min = points.min()
    val max = points.max()
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier) {
        val range = (max - min).takeIf { it > 0 } ?: 1.0
        val path = Path()
        points.forEachIndexed { i, v ->
            val x = i.toFloat() / (points.size - 1) * size.width
            val y = size.height - ((v - min) / range).toFloat() * size.height
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(width = 4f))
    }
}
