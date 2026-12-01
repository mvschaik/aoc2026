package day01

import runDay


fun List<Int>.prod() = reduce { acc, value -> acc * value }

fun numCounts(lines: List<String>) = lines.map { it.toInt() }
    .groupBy { it }
    .mapValues { it.value.size }
    .toList()

fun part1(lines: List<String>): Int =
    numCounts(lines)
        .sortedByDescending { it.second }
        .take(3)
        .map { it.first }
        .prod()

fun part2(lines: List<String>): Int =
    numCounts(lines)
        .sortedBy { it.second }
        .take(3)
        .map { it.first }
        .prod()

fun main() = runDay(1, ::part1, ::part2)
