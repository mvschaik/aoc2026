package day05

import runDayText


sealed interface Key {
  operator fun invoke(x: Int): Int
  class Number(val value: Int) : Key {
    override fun invoke(x: Int) = x * 10 + value
  }

  class Mult(val value: Int) : Key {
    override fun invoke(x: Int) = value * x
  }

  class Div(val value: Int) : Key {
    override fun invoke(x: Int) = x / value
  }

  data object Oct : Key {
    override fun invoke(x: Int) = x.toString(8).toInt()
  }

  data object Bksp : Key {
    override fun invoke(x: Int) = x / 10
  }

  class Replace(val from: Char, val to: Char) : Key {
    override fun invoke(x: Int) = x.toString().replace(from, to).toInt()
  }
}

val KEY_RE = Regex("""\[([^]]+)]""")
val REPLACE_RE = Regex("""(\d)->(\d)""")

fun parseKeys(line: String): List<Key> = KEY_RE.findAll(line).map { parseKey(it.groupValues[1]) }.toList()

fun parseKey(s: String): Key = when {
  s == "oct" -> Key.Oct
  s == "bksp" -> Key.Bksp
  s.startsWith('*') -> Key.Mult(s.drop(1).toInt())
  s.startsWith('/') -> Key.Div(s.drop(1).toInt())
  "->" in s -> {
    val (from, to) = REPLACE_RE.matchEntire(s)!!.destructured
    Key.Replace(from[0], to[0])
  }

  else -> Key.Number(s.toInt())
}

private fun reachableValues(keys: List<Key>, maxSteps: Int, maxValue: Int): Set<Int> {
  val seen = mutableSetOf(0)
  var frontier = listOf(0)
  var steps = 0

  while (frontier.isNotEmpty() && steps < maxSteps) {
    frontier = buildList {
      for (n in frontier) {
        for (k in keys) {
          val next = k(n)
          if (next < maxValue && seen.add(next)) {
            add(next)
          }
        }
      }
    }
    steps++
  }
  return seen
}

fun part1(input: String) = reachableValues(parseKeys(input), maxSteps = 3, maxValue = Int.MAX_VALUE).sum()

fun part2(input: String) = reachableValues(parseKeys(input), maxSteps = Int.MAX_VALUE, maxValue = 10000).sum()

fun main() = runDayText(5, ::part1, ::part2)
