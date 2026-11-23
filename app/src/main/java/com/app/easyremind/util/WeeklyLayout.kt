package com.app.easyremind.util

import com.app.easyremind.data.ClassEntity
import java.time.DayOfWeek

/** Shared ordering for the header, class columns and list filters. */
object WeeklyLayout {
    fun orderedDays(firstDay: String): List<DayOfWeek> {
        val first = runCatching { DayOfWeek.valueOf(firstDay.uppercase()) }
            .getOrDefault(DayOfWeek.MONDAY)
        return (0..6).map { first.plus(it.toLong()) }
    }

    data class Placement(val clazz: ClassEntity, val lane: Int, val lanes: Int)

    /** Allocate overlapping classes side by side, including chained overlaps. */
    fun placements(classes: List<ClassEntity>): List<Placement> {
        val sorted = classes.filter { it.isEnabled && it.endMin > it.startMin }
            .sortedWith(compareBy<ClassEntity> { it.startMin }.thenBy { it.endMin }.thenBy { it.id })
        val result = mutableListOf<Placement>()
        var group = mutableListOf<ClassEntity>()
        var groupEnd = -1
        fun flush() {
            val ends = mutableListOf<Int>()
            val allocated = group.map { clazz ->
                val free = ends.indexOfFirst { it <= clazz.startMin }
                val lane = if (free < 0) ends.size.also { ends.add(clazz.endMin) }
                    else free.also { ends[it] = clazz.endMin }
                clazz to lane
            }
            result += allocated.map { (clazz, lane) -> Placement(clazz, lane, ends.size) }
            group = mutableListOf()
        }
        sorted.forEach { clazz ->
            if (group.isNotEmpty() && clazz.startMin >= groupEnd) flush()
            if (group.isEmpty()) groupEnd = clazz.endMin
            group.add(clazz)
            groupEnd = maxOf(groupEnd, clazz.endMin)
        }
        flush()
        return result
    }
}
