package day03

import runDay


data class Coord(val x: Int, val y: Int)

private fun makeMap(lines: List<String>) = lines.withIndex().flatMap { (row, line) ->
  line.withIndex().map { (col, char) ->
    Coord(col, row) to char
  }
}.filter { it.second == '#' }.toMap()

fun part1(lines: List<String>): Int {
  val map = makeMap(lines)
  var count = 0
  for (row in lines.indices) {
    for (col1 in lines[row].indices) {
      for (col2 in (col1 + 1..<lines[row].length)) {
        val size = col2 - col1
        if (Coord(col1, row + size) in map &&
            Coord(col2, row + size) in map)
          count++
      }
    }
  }
  return count
}

fun part2(lines: List<String>): Int {
  val map = makeMap(lines)

  var count = 0
  for (pos1 in map.keys) {
    for (pos2 in map.keys) {
      if (pos1 == pos2) continue

      val dx = pos2.x - pos1.x
      val dy = pos2.y - pos1.y

      if (Coord(pos1.x - dy, pos1.y + dx) in map &&
          Coord(pos2.x - dy, pos2.y + dx) in map) {
        count++
      }

    }
  }
  return count / 4
}

fun main() = runDay(3, ::part1, ::part2)
