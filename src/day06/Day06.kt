package day06

import runDay


data class Coord(val x: Int, val y: Int) {
  operator fun minus(coord: Coord) = Coord(x - coord.x, y - coord.y)
  operator fun times(coord: Coord) = Coord(x * coord.x, y * coord.y)
  operator fun plus(offset: Coord) = Coord(x + offset.x, y + offset.y)
  fun rotate90() = Coord(-y, x)
}

val ALL_TRANSFORMS: List<(Coord) -> Coord> = buildList {
  for (flip in listOf(Coord(1, 1), Coord(1, -1), Coord(-1, 1), Coord(-1, -1))) {
    add { c -> c * flip }
    add { c -> c.rotate90() * flip }
  }
}

data class Grid(val rows: List<List<Int>>) {
  val size = rows.size
  operator fun invoke(x: Int, y: Int): Int = rows[y][x]
  fun find(it: Int): Coord? {
    rows.forEachIndexed { y, row ->
      row.forEachIndexed { x, el ->
        if (el == it) return Coord(x, y)
      }
    }
    return null
  }
}

fun parseGraph(lines: List<String>) = buildMap {
  for (line in lines) {
    val (fromStr, tos) = line.split("-")
    val from = fromStr.toInt()
    for (toStr in tos.split(",")) {
      val to = toStr.toInt()
      getOrPut(from) { mutableSetOf() }.add(to)
      getOrPut(to) { mutableSetOf() }.add(from)
    }
  }
}

fun buildGrid(graph: Map<Int, Set<Int>>): Grid {
  val corner = graph.entries.find { (_, v) -> v.size == 2 }!!.key

  val seen = mutableSetOf(corner)
  val grid = mutableListOf<List<Int>>()
  var currentRow = mutableListOf(corner)

  do {
    // Sides have size < 4.
    val next = graph[currentRow.last()]!!.first { it !in seen && graph[it]!!.size < 4 }
    currentRow.add(next)
    seen.add(next)
  } while (graph[next]!!.size > 2) // Stop at next corner.

  do {
    grid.add(currentRow)
    currentRow = mutableListOf()
    for (el in grid.last()) {
      val next = graph[el]!!.first { it !in seen }
      currentRow.add(next)
      seen.add(next)
    }
  } while (seen.size < graph.size)
  grid.add(currentRow)

  return Grid(grid)
}

fun part1(lines: List<String>): Int {
  val graph = parseGraph(lines)
  val grid = buildGrid(graph)

  return grid((grid.size - 1) / 2, (grid.size - 1) / 2)
}

fun part2(lines: List<String>): String {
  val graph = parseGraph(lines)
  val grid = buildGrid(graph)

  val anchors = listOf(1, 2, 3, 7, 2026).mapNotNull { key -> grid.find(key)?.let { key to it } }.toMap()

  val expected = if (2026 in anchors)
    mapOf(1 to Coord(47, 30), 2 to Coord(29, 59), 3 to Coord(56, 35))
  else
    mapOf(1 to Coord(11, 20), 2 to Coord(10, 22), 3 to Coord(12, 20))
  val needed = if (2026 in anchors) 2026 else 7

  val found = ALL_TRANSFORMS.firstNotNullOf { transform ->
    val offset = expected[1]!! - transform(anchors[1]!!)
    if (transform(anchors[2]!!) + offset == expected[2]!! &&
        transform(anchors[3]!!) + offset == expected[3]!!
    ) {
      transform(anchors[needed]!!) + offset
    } else null
  }

  return "${found.x},${found.y}"
}

fun main() = runDay(6, ::part1, ::part2)
