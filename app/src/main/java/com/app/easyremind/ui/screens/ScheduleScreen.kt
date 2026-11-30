package com.app.easyremind.ui.screens

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import com.app.easyremind.util.ClassStatus
import com.app.easyremind.util.classStatus
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.TextButton
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.app.easyremind.util.WeeklyLayout
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.app.easyremind.data.ClassEntity
import com.app.easyremind.ui.components.EmptyState
import com.app.easyremind.ui.components.NeoButton
import com.app.easyremind.ui.components.NeoCard
import com.app.easyremind.ui.components.NeoSegmentedToggle
import com.app.easyremind.ui.viewmodel.ScheduleUiState
import com.app.easyremind.util.ScheduleMath
import java.time.DayOfWeek
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    state: ScheduleUiState,
    onAddClass: () -> Unit,
    onOpenClass: (Long) -> Unit,
    onSelectDay: (DayOfWeek?) -> Unit,
    onToggleView: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var previewClassId by remember { mutableStateOf<Long?>(null) }
    state.classes.firstOrNull { it.id == previewClassId }?.let { clazz ->
        ModalBottomSheet(onDismissRequest = { previewClassId = null }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(clazz.subjectName, style = MaterialTheme.typography.headlineMedium)
                Text(ScheduleMath.dayNamesOf(clazz.daysBitmask), color = MaterialTheme.colorScheme.primary)
                Text(ScheduleMath.formatTimeRange(clazz.startMin, clazz.endMin))
                Text("Room: ${clazz.room.ifBlank { "Not specified" }}")
                Text("Instructor: ${clazz.instructor.ifBlank { "Not specified" }}")
                Text("Reminder: ${clazz.reminderMinutes} minutes before")
                NeoButton("Open class / Edit", onClick = { previewClassId = null; onOpenClass(clazz.id) })
                TextButton(onClick = { previewClassId = null }) { Text("Close") }
            }
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 8.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "Schedule",
                style = MaterialTheme.typography.headlineSmall,
                fontSize = 22.sp, lineHeight = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Your weekly timetable", modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onAddClass) { Text("+ Add class") }
            }
            NeoSegmentedToggle(
                options = listOf("List", "Grid"),
                selectedIndex = if (state.gridMode) 1 else 0,
                onSelect = { index -> onToggleView(index == 1) },
            )
            Spacer(Modifier.height(8.dp))
        }

        if (state.classes.isEmpty()) {
            EmptyState(
                icon = {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(44.dp).height(44.dp),
                    )
                },
                title = "No classes yet",
                subtitle = "Add your first class to build your weekly schedule.",
                action = {
                    NeoButton(text = "+ Add Class", onClick = onAddClass)
                },
            )
            return@Column
        }

        if (state.gridMode) {
            WeeklyGrid(
                classes = state.classes,
                subjectColors = state.subjectColors,
                weekStartsOn = state.settings.weekStartsOn,
                onOpenClass = { previewClassId = it },
            )
        } else {
            DayList(
                state = state,
                onOpenClass = onOpenClass,
                onSelectDay = onSelectDay,
            )
        }
    }
}

// List view

@Composable
private fun DayList(
    state: ScheduleUiState,
    onOpenClass: (Long) -> Unit,
    onSelectDay: (DayOfWeek?) -> Unit,
) {
    val allDays = WeeklyLayout.orderedDays(state.settings.weekStartsOn)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp, top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    DayFilterChip(
                        label = "All",
                        selected = state.selectedDay == null,
                        onClick = { onSelectDay(null) },
                    )
                }
            items(
                items = allDays,
                key = { it.value }
            ) { day ->
                DayFilterChip(
                    label = ScheduleMath.dayNames[day.value - 1],
                    selected = state.selectedDay == day,
                    onClick = { onSelectDay(day) },
                )
            }
            }
            Spacer(Modifier.height(12.dp))
        }

        fun classesFor(day: DayOfWeek): List<ClassEntity> =
            state.classes
                .filter { ScheduleMath.hasDay(it.daysBitmask, day) }
                .sortedBy { it.startMin }

        val selected = state.selectedDay
        val daysToShow = if (selected == null) allDays else listOf(selected)
        for (day in daysToShow) {
            val dayClasses = classesFor(day)
            item {
                Column {
                    Text(
                        text = ScheduleMath.dayNames[day.value - 1],
                        style = MaterialTheme.typography.titleSmall,
                        color = if (day == state.now.dayOfWeek) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (dayClasses.isEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "No classes this day.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
            items(
                items = dayClasses,
                key = { "${day.value}-${it.id}" },
            ) { clazz ->
                ScheduleRowCard(
                    clazz = clazz,
                    status = classStatus(clazz, day, state.classes, state.now),
                    color = subjectColor(clazz.subjectName, state.subjectColors),
                    showRoom = state.settings.showRoom,
                    showInstructor = state.settings.showInstructor,
                    onClick = { onOpenClass(clazz.id) },
                )
            }
        }
    }
}

@Composable
private fun DayFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface,
                shape,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clickable { onClick() },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun ScheduleRowCard(
    clazz: ClassEntity,
    onClick: () -> Unit,
    showRoom: Boolean = true,
    showInstructor: Boolean = true,
    status: ClassStatus? = null,
    color: Color,
) {
    NeoCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = 0.dp,
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(color))
            Row(
                Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    ScheduleMath.formatTime(clazz.startMin),
                    modifier = Modifier.width(72.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top) {
                        Text(clazz.subjectName, modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface)
                        status?.let { ClassStatusBadge(it) }
                    }
                    val details = listOfNotNull(
                        clazz.room.takeIf { showRoom && it.isNotBlank() },
                        clazz.instructor.takeIf { showInstructor && it.isNotBlank() },
                    ).joinToString(" · ")
                    if (details.isNotBlank()) Text(details,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(ScheduleMath.formatTimeRange(clazz.startMin, clazz.endMin),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ClassStatusBadge(status: ClassStatus) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.5f
    val background = when (status) {
        ClassStatus.Ongoing -> if (dark) Color(0xFF204F3E) else Color(0xFFD0F2DF)
        ClassStatus.UpNext -> colors.primaryContainer
        else -> colors.surfaceVariant
    }
    val foreground = when (status) {
        ClassStatus.Ongoing -> if (dark) Color(0xFFA8E8C7) else Color(0xFF145C39)
        ClassStatus.UpNext -> colors.onPrimaryContainer
        else -> colors.onSurfaceVariant
    }
    Text(status.label,
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(background)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        color = foreground, fontSize = 10.sp, lineHeight = 12.sp,
        fontWeight = FontWeight.Medium, maxLines = 1)
}
// Grid view

internal fun subjectColor(subject: String, assignments: Map<String, Int>): Color =
    Color(assignments[com.app.easyremind.util.SubjectColors.key(subject)] ?: 0xFFB9BDFB.toInt())
@Composable
private fun WeeklyGrid(
    classes: List<ClassEntity>,
    subjectColors: Map<String, Int>,
    weekStartsOn: String,
    onOpenClass: (Long) -> Unit,
) {
    val today = LocalDate.now()
    val days = WeeklyLayout.orderedDays(weekStartsOn)
    val weekStart = today.minusDays(((today.dayOfWeek.value - days.first().value + 7) % 7).toLong())
    val enabled = classes.filter { it.isEnabled && it.endMin > it.startMin }
    val startHour = ((enabled.minOfOrNull { it.startMin } ?: 8 * 60) / 60).coerceIn(0, 23)
    val endHour = (((enabled.maxOfOrNull { it.endMin } ?: 17 * 60) + 59) / 60).coerceIn(startHour + 1, 24)
    var fullWeek by rememberSaveable { mutableStateOf(false) }
    val horizontal = rememberScrollState()
    val vertical = rememberScrollState()
    val lineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val primary = MaterialTheme.colorScheme.primary
    val dateFormat = DateTimeFormatter.ofPattern("MMM d", Locale.US)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val gutter = 38.dp
        // Fit five days by default; the overview toggle fits all seven.
        val visibleDays = if (fullWeek) 7 else 5
        val dayWidth = ((maxWidth - 16.dp - gutter) / visibleDays).coerceAtLeast(28.dp)
        val hourHeight = if (fullWeek) 44.dp else 50.dp
        val bodyHeight = hourHeight * (endHour - startHour)
        val headerHeight = 40.dp
        val subjectSize = if (fullWeek) 10.sp else 11.sp
        val timeSize = if (fullWeek) 9.sp else 10.sp

        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${weekStart.format(dateFormat)} - ${weekStart.plusDays(6).format(dateFormat)}, ${today.year}",
                    modifier = Modifier.weight(1f), fontSize = 12.sp, lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                TextButton(onClick = { fullWeek = !fullWeek }) {
                    Text(if (fullWeek) "5 days" else "7 days", fontSize = 12.sp)
                }
            }
            Text(if (fullWeek) "Full week · Tap a class for details" else "Swipe for weekends · Tap a class for details",
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 6.dp),
                fontSize = 10.sp, lineHeight = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp)) {
                Column(Modifier.width(gutter)) {
                    Box(Modifier.height(headerHeight).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Time", fontSize = 10.sp)
                    }
                    Box(Modifier.weight(1f).verticalScroll(vertical)) {
                        Box(Modifier.height(bodyHeight + 48.dp).width(gutter)) {
                            (startHour..endHour).forEach { hour ->
                                Text(hourLabel(hour), modifier = Modifier.offset(y = hourHeight * (hour - startHour)),
                                    fontSize = 10.sp, lineHeight = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Column(Modifier.weight(1f).horizontalScroll(horizontal)) {
                    Row(Modifier.width(dayWidth * 7).height(headerHeight)) {
                        days.forEachIndexed { index, day ->
                            val date = weekStart.plusDays(index.toLong())
                            val selected = date == today
                            Column(Modifier.width(dayWidth).height(headerHeight).padding(2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) primary else MaterialTheme.colorScheme.surface),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center) {
                                val ink = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                Text(day.name.take(3).lowercase().replaceFirstChar(Char::uppercase), color = ink,
                                    fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold)
                                Text(date.dayOfMonth.toString(), color = ink, fontSize = 9.sp, lineHeight = 11.sp)
                            }
                        }
                    }
                    Box(Modifier.weight(1f).verticalScroll(vertical)) {
                        Box(Modifier.width(dayWidth * 7).height(bodyHeight + 48.dp)) {
                            Canvas(Modifier.width(dayWidth * 7).height(bodyHeight)) {
                                for (i in 0..7) {
                                    val x = dayWidth.toPx() * i
                                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height))
                                }
                                for (i in 0..(endHour - startHour)) {
                                    val y = hourHeight.toPx() * i
                                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y))
                                }
                            }
                            days.forEachIndexed { index, day ->
                                WeeklyLayout.placements(enabled.filter { ScheduleMath.hasDay(it.daysBitmask, day) }).forEach { placement ->
                                    val clazz = placement.clazz
                                    val duration = clazz.endMin - clazz.startMin
                                    val laneWidth = dayWidth / placement.lanes
                                    val color = subjectColor(clazz.subjectName, subjectColors)
                                    val ink = if (color.luminance() < 0.179f) Color.White else Color(0xFF17213C)
                                    Column(Modifier.offset(
                                        x = dayWidth * index + laneWidth * placement.lane + 2.dp,
                                        y = hourHeight * ((clazz.startMin - startHour * 60) / 60f) + 1.dp)
                                        .width((laneWidth - 4.dp).coerceAtLeast(1.dp))
                                        .height((hourHeight * (duration / 60f) - 2.dp).coerceAtLeast(1.dp))
                                        .clip(RoundedCornerShape(7.dp)).background(color)
                                        .semantics { contentDescription = "${day.name}, ${clazz.subjectName}, ${ScheduleMath.formatTimeRange(clazz.startMin, clazz.endMin)}" }
                                        .clickable { onOpenClass(clazz.id) }.padding(4.dp)) {
                                        Text(clazz.subjectName, color = ink, fontSize = subjectSize, lineHeight = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = if (duration >= 90) 3 else if (duration >= 45) 2 else 1,
                                            overflow = TextOverflow.Ellipsis)
                                        if (duration >= 45) {
                                            Spacer(Modifier.height(2.dp))
                                            Text(compactTimeRange(clazz.startMin, clazz.endMin), color = ink,
                                                fontSize = timeSize, lineHeight = 12.sp,
                                                maxLines = if (duration >= 90) 2 else 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun compactTimeRange(start: Int, end: Int): String {
    fun clock(minutes: Int): String {
        val hour = minutes / 60 % 12
        val minute = minutes % 60
        return "${if (hour == 0) 12 else hour}" + if (minute == 0) "" else ":${minute.toString().padStart(2, '0')}"
    }
    val startPeriod = if (start < 12 * 60) "am" else "pm"
    val endPeriod = if (end < 12 * 60) "am" else "pm"
    return if (startPeriod == endPeriod) "${clock(start)}-${clock(end)}$endPeriod"
        else "${clock(start)}$startPeriod-${clock(end)}$endPeriod"
}

private fun hourLabel(hour: Int): String {
    val h = hour % 24
    return "${if (h % 12 == 0) 12 else h % 12} ${if (h < 12) "AM" else "PM"}"
}