package day02

import runDayText


private const val order = "roygbv"
private const val twoOrders = order + order
private val distances = order.flatMap { c1 ->
  order.map { c2 ->
    val first = twoOrders.indexOf(c1)
    val next = twoOrders.indexOf(c2, startIndex = first + 1)
    "$c1$c2" to (next - first)
  }
}.toMap()

fun part1(program: String) =
  "r$program"
    .windowed(2)
    .sumOf { distances[it]!! }

fun part2(program: String): Int {
  val charCounts = "r$program".toList().groupBy { it }.mapValues { it.value.size }
  val availableChars = charCounts.keys.toMutableSet()
  var distance = 0
  var currentChar = 'r'

  while (true) {
    availableChars.remove(currentChar)
    distance += (charCounts[currentChar]!! - 1) * order.length

    if (availableChars.isEmpty()) break

    val nextChar =
      twoOrders
        .reversed()
        .substringAfter(currentChar)
        .first { it in availableChars }
    distance += distances["$currentChar$nextChar"]!!
    currentChar = nextChar
  }
  return distance
}

fun main() = runDayText(2, ::part1, ::part2)
