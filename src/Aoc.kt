import java.nio.file.Files
import java.nio.file.Path
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.measureTimedValue

enum class InputMode {
    ALL, TEST, INPUT;

    companion object {
        fun default(): InputMode = when (System.getProperty("aoc.mode")?.lowercase()) {
            "test", "t" -> TEST
            "input", "i", "real" -> INPUT
            else -> ALL
        }
    }
}

fun runDay(
    day: Int,
    part1: (List<String>) -> Any?,
    part2: ((List<String>) -> Any?)? = null,
    test1: Any? = null,
    test2: Any? = null,
    mode: InputMode = InputMode.default(),
) {
    runDayInternal(
        day = day,
        parse = { text -> text.reader().readLines() },
        part1 = part1,
        part2 = part2,
        test1 = test1,
        test2 = test2,
        mode = mode,
    )
}

fun runDayText(
    day: Int,
    part1: (String) -> Any?,
    part2: ((String) -> Any?)? = null,
    test1: Any? = null,
    test2: Any? = null,
    mode: InputMode = InputMode.default(),
) {
    runDayInternal(
        day = day,
        parse = { text -> text.trimEnd('\r', '\n') },
        part1 = part1,
        part2 = part2,
        test1 = test1,
        test2 = test2,
        mode = mode,
    )
}

private fun <T> runDayInternal(
    day: Int,
    parse: (String) -> T,
    part1: (T) -> Any?,
    part2: ((T) -> Any?)?,
    test1: Any?,
    test2: Any?,
    mode: InputMode,
) {
    val label = "%02d".format(day)
    println("=== Day $label ===")

    val testText1 = readPuzzleFile(day, "test.txt")
    val testText2 = readPuzzleFile(day, "test2.txt")?.takeIf { !it.isEffectivelyEmpty() } ?: testText1
    val inputText = readPuzzleFile(day, "input.txt")

    runPart("Part 1", part1, parse, testText1, inputText, test1, mode)
    if (part2 != null) {
        runPart("Part 2", part2, parse, testText2, inputText, test2, mode)
    }
}

private fun <T> runPart(
    name: String,
    solve: (T) -> Any?,
    parse: (String) -> T,
    testText: String?,
    inputText: String?,
    expectedTest: Any?,
    mode: InputMode,
) {
    println(name)
    try {
        if (mode == InputMode.ALL || mode == InputMode.TEST) {
            runInput("test", testText, parse, solve, expectedTest)
        }
        if (mode == InputMode.ALL || mode == InputMode.INPUT) {
            runInput("input", inputText, parse, solve, expected = null)
        }
    } catch (_: NotImplementedError) {
        println("  (not implemented yet)")
    }
}

private fun <T> runInput(
    label: String,
    rawText: String?,
    parse: (String) -> T,
    solve: (T) -> Any?,
    expected: Any?,
) {
    val padded = "$label:".padEnd(6)
    if (rawText == null) {
        println("  $padded (missing)")
        return
    }
    if (rawText.isEffectivelyEmpty()) {
        println("  $padded (empty)")
        return
    }

    val (result, elapsed) = measureTimedValue {
        solve(parse(rawText))
    }

    val check = when {
        expected == null -> ""
        result?.toString() == expected.toString() -> " ✓"
        else -> " ✗ (expected $expected)"
    }
    println("  $padded $result$check (${formatDuration(elapsed)})")
}

private fun String.isEffectivelyEmpty(): Boolean = trim('\r', '\n').isEmpty()

private fun formatDuration(d: Duration): String = when {
    d.inWholeMilliseconds < 1 -> "${d.inWholeMicroseconds} µs"
    d.inWholeSeconds < 1 -> String.format(Locale.ROOT, "%.2f ms", d.inWholeMicroseconds / 1000.0)
    else -> String.format(Locale.ROOT, "%.2f s", d.inWholeMilliseconds / 1000.0)
}

private fun readPuzzleFile(day: Int, fileName: String): String? {
    val dayDir = String.format(Locale.ROOT, "day%02d", day)
    val localPath = Path.of("src", dayDir, fileName)
    if (Files.exists(localPath)) {
        return Files.readString(localPath)
    }
    val resource = Thread.currentThread().contextClassLoader.getResource("$dayDir/$fileName")
        ?: ClassLoader.getSystemResource("$dayDir/$fileName")
        ?: return null
    return Files.readString(Path.of(resource.toURI()))
}
