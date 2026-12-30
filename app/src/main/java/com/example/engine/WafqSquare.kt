package com.example.engine

/**
 * نتیجه ساخت مربع وفق با روش سنتی «أس و جبر».
 *
 * وفق مثلث (۳×۳): أس ۱۲ است؛ عدد وفق منهای ۱۲ بر ۳ تقسیم می‌شود.
 * وفق مربع (۴×۴): أس ۳۰ است؛ عدد وفق منهای ۳۰ بر ۴ تقسیم می‌شود.
 * خارج قسمت «مفتاح» است و عددها از مفتاح، یکی‌یکی در خانه‌ها
 * به ترتیب الگوی وفق قرار می‌گیرند. اگر تقسیم باقی‌مانده داشته
 * باشد، در «خانه جبر» یک عدد جا می‌افتد و از آن خانه به بعد
 * همه عددها یک واحد بیشتر می‌شوند.
 *
 * در وفق مربع با این روش جمع همه سطرها، ستون‌ها و هر دو قطر
 * دقیقاً برابر عدد وفق می‌شود. در وفق مثلثِ دارای جبر، جمع
 * سطرها و ستون‌ها و یک قطر دقیق است و قطر دیگر به اندازه
 * باقی‌مانده تفاوت دارد؛ این همان جبر سنتی وفق مثلث است.
 */
data class WafqSquareResult(
    val total: Int,
    val side: Int,
    val key: Int,
    val lock: Int,
    val remainder: Int,
    val correctionHouse: Int?,
    val cells: List<List<Int>>,
    val houses: List<List<Int>>,
    val rowSums: List<Int>,
    val columnSums: List<Int>,
    val mainDiagonalSum: Int,
    val antiDiagonalSum: Int
)

object WafqSquare {

    // الگوی خانه‌های وفق مثلث؛ عدد هر خانه ترتیب قرار گرفتن آن است.
    private val TRIANGLE_PATTERN = listOf(
        listOf(4, 9, 2),
        listOf(3, 5, 7),
        listOf(8, 1, 6)
    )

    // الگوی خانه‌های وفق مربع؛ با جبر در خانه‌های ۱۳، ۹ و ۵
    // جمع سطرها، ستون‌ها و هر دو قطر دقیق می‌ماند.
    private val SQUARE_PATTERN = listOf(
        listOf(7, 12, 1, 14),
        listOf(2, 13, 8, 11),
        listOf(16, 3, 10, 5),
        listOf(9, 6, 15, 4)
    )

    /**
     * ساخت وفق برای [total] با ضلع [side] (فقط ۳ یا ۴).
     *
     * اگر مفتاح کمتر از یک شود، وفق سنتی با عددهای مثبت ساخته
     * نمی‌شود و نتیجه null است: وفق مثلث دست‌کم عدد ۱۵ و وفق
     * مربع دست‌کم عدد ۳۴ می‌خواهد.
     */
    fun build(total: Int, side: Int): WafqSquareResult? {
        val pattern = when (side) {
            3 -> TRIANGLE_PATTERN
            4 -> SQUARE_PATTERN
            else -> return null
        }
        val base = when (side) {
            3 -> 12
            else -> 30
        }

        val afterBase = total - base
        if (afterBase < side) return null

        val key = afterBase / side
        val remainder = afterBase % side
        val correctionHouse = if (remainder == 0) {
            null
        } else {
            (side - remainder) * side + 1
        }

        fun valueOfHouse(house: Int): Int {
            val correction = if (
                correctionHouse != null && house >= correctionHouse
            ) {
                1
            } else {
                0
            }
            return key + (house - 1) + correction
        }

        val cells = pattern.map { row -> row.map(::valueOfHouse) }
        val rowSums = cells.map { it.sum() }
        val columnSums = (0 until side).map { column ->
            cells.sumOf { row -> row[column] }
        }
        val mainDiagonalSum = (0 until side).sumOf { cells[it][it] }
        val antiDiagonalSum = (0 until side).sumOf {
            cells[it][side - 1 - it]
        }

        return WafqSquareResult(
            total = total,
            side = side,
            key = key,
            lock = cells.flatten().max(),
            remainder = remainder,
            correctionHouse = correctionHouse,
            cells = cells,
            houses = pattern,
            rowSums = rowSums,
            columnSums = columnSums,
            mainDiagonalSum = mainDiagonalSum,
            antiDiagonalSum = antiDiagonalSum
        )
    }
}
