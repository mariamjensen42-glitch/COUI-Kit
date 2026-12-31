package com.itos.coui.touchindex

import kotlin.math.ceil

internal data class TouchIndexBand(
    val first: Int,
    val end: Int,
    val top: Int,
    val bottom: Int,
    val isGroup: Boolean = false,
) {
    val center: Int get() = (top + bottom) / 2
    val itemHeight: Int get() = ((bottom - top) / (end - first)).coerceAtLeast(1)

    fun indexAt(y: Int): Int {
        if (!isGroup) return first
        val offset = (ceil((y - top).toDouble() / itemHeight).toInt() - 1).coerceIn(0, end - first - 1)
        return first + offset
    }
}

private data class Compression(
    val level: Int,
    val groups: Int,
    val rows: Int,
    val threshold: Int,
) {
    fun sizeOfGroup(index: Int, count: Int): Int {
        val grouped = count - rows + groups
        val remainder = grouped % groups
        val getsExtra = index >= groups - remainder
        return grouped / groups + if (getsExtra) 1 else 0
    }
}

internal fun touchIndexBands(
    count: Int,
    height: Int,
    edgePadding: Int,
    thresholdStep: Int,
    rowStep: Int,
    leadingHeight: Int,
): List<TouchIndexBand> {
    val first = if (leadingHeight > 0) 1 else 0
    val textCount = count - first
    val available = height - edgePadding * 2
    val fullHeight = thresholdStep * textCount + leadingHeight
    val profile = if (available >= fullHeight) {
        Compression(0, 0, textCount, fullHeight)
    } else if (textCount >= 9) {
        (1..5).asSequence()
            .mapNotNull { level -> compression(level, textCount, thresholdStep, leadingHeight) }
            .firstOrNull { available >= it.threshold }
    } else {
        null
    } ?: return emptyList()

    return buildList {
        var top = edgePadding
        if (first == 1) {
            add(TouchIndexBand(0, 1, top, top + leadingHeight))
            top += leadingHeight
        }
        var index = first
        var groups = 0
        var plain = 0
        while (index < count) {
            val isGroup = plain != 0 && groups < profile.groups
            val size = if (isGroup) profile.sizeOfGroup(groups, textCount) else 1
            val next = (index + size).coerceIn(index + 1, count)
            add(TouchIndexBand(index, next, top, top + rowStep, isGroup))
            top += rowStep
            index = next
            if (isGroup) {
                groups++
                plain = if (profile.level < 5) 0 else plain + 1
            } else {
                plain++
            }
        }
    }
}

private fun compression(level: Int, count: Int, step: Int, leading: Int): Compression? {
    if (level == 5) return Compression(level, 6, 9, step * 9 + leading)
    val interior = count - 1
    val extra = if (level == 1) {
        if (interior % 2 == 0) 2 else 1
    } else {
        interior % (level + 1)
    }
    val rows = if (level == 1) count - extra else count - interior / (level + 1) * (level - 1) - extra
    if (rows < 9) return null
    val groups = if (level == 1) (rows - 2) / 2 else interior / (level + 1)
    return Compression(level, groups, rows, step * rows + leading)
}
