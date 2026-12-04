package day04

import runDay

fun solveBarcode(line: String) = (1..line.length).first { seqLen ->
  (0..seqLen).all { pos ->
    val neededChars = line.slice(pos..<line.length step seqLen).toSet() - setOf('?')
    neededChars.size <= 1
  }
}

fun part1(lines: List<String>) = lines.sumOf(::solveBarcode)

fun part2(lines: List<String>) = solveBarcode(lines.joinToString(separator = ""))

fun main() = runDay(4, ::part1, ::part2)
