package com.app.easyremind.util

import java.util.Locale
import kotlin.math.abs

object SubjectColors {
    private val palette = listOf(
        0xFFF2B66D.toInt(), 0xFF8FC3F2.toInt(), 0xFFA6E3E9.toInt(),
        0xFF70C9A5.toInt(), 0xFFB9BDFB.toInt(), 0xFFE8A2B8.toInt(),
        0xFFE5D57A.toInt(), 0xFFEC9C87.toInt(),
    )

    fun key(subject: String): String =
        subject.trim().lowercase(Locale.ROOT).replace(Regex("""\s+"""), " ")

    fun assign(subjects: List<String>, saved: Map<String, Int>): Map<String, Int> {
        val result = linkedMapOf<String, Int>()
        val used = mutableSetOf<Int>()
        // Keep old assignments, including deleted subjects, for undo and re-adding.
        saved.forEach { (subject, color) ->
            val name = key(subject)
            if (name.isNotBlank() && name !in result && used.add(color)) result[name] = color
        }
        subjects.map(::key).filter { it.isNotBlank() }.distinct().sorted().forEach { name ->
            if (name !in result) {
                val preferred = name.hashCode().mod(palette.size)
                val available = (palette.indices).map { palette[(preferred + it) % palette.size] }
                    .firstOrNull { it !in used }
                var index = 0
                var color = available ?: extraColor(index++)
                while (color in used) color = extraColor(index++)
                result[name] = color
                used.add(color)
            }
        }
        return result
    }

    // Expand the palette without reusing an existing RGB value.
    private fun extraColor(index: Int): Int {
        val hue = (index * 137.508) % 360
        val chroma = 0.32 + (index / 360 % 3) * 0.06
        val x = chroma * (1 - abs((hue / 60) % 2 - 1))
        val components = when {
            hue < 60 -> doubleArrayOf(chroma, x, 0.0)
            hue < 120 -> doubleArrayOf(x, chroma, 0.0)
            hue < 180 -> doubleArrayOf(0.0, chroma, x)
            hue < 240 -> doubleArrayOf(0.0, x, chroma)
            hue < 300 -> doubleArrayOf(x, 0.0, chroma)
            else -> doubleArrayOf(chroma, 0.0, x)
        }
        val channels = components.map { ((it + 0.92 - chroma) * 255).toInt().coerceIn(0, 255) }
        return (0xFF shl 24) or (channels[0] shl 16) or (channels[1] shl 8) or channels[2]
    }
}
