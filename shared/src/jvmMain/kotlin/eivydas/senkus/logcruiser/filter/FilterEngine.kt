package eivydas.senkus.logcruiser.filter

import eivydas.senkus.logcruiser.index.FilteredLogFileIndex
import eivydas.senkus.logcruiser.index.IntArrayBuilder
import eivydas.senkus.logcruiser.index.LogFileIndex
import eivydas.senkus.logcruiser.index.OffsetLineReader
import eivydas.senkus.logcruiser.model.FilterDef
import eivydas.senkus.logcruiser.model.FilterKind
import eivydas.senkus.logcruiser.model.FilterType
import eivydas.senkus.logcruiser.model.IncludeMatchMode
import eivydas.senkus.logcruiser.model.TransformDef
import eivydas.senkus.logcruiser.transform.TransformEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

object FilterEngine {
  suspend fun filter(
      index: LogFileIndex,
      reader: OffsetLineReader,
      filters: List<FilterDef>,
      includeMatchMode: IncludeMatchMode = IncludeMatchMode.Any,
      quickFilter: FilterDef? = null,
      transforms: List<TransformDef> = emptyList(),
  ): FilteredLogFileIndex =
      withContext(Dispatchers.IO) {
        val activeFilters = filters.filter { it.enabled }
        val activeQuickFilter = quickFilter?.takeIf { it.enabled }
        if (activeFilters.isEmpty() && activeQuickFilter == null) {
          return@withContext FilteredLogFileIndex.all(index)
        }

        // Excludes always use OR semantics; an active exclude matching the line removes it.
        val includeFilters = activeFilters.filter { it.kind == FilterKind.Include }
        val excludeFilters = activeFilters.filter { it.kind == FilterKind.Exclude }
        val visibleSourceLineIndexes = IntArrayBuilder()

        for (sourceLineIndex in 0 until index.lineCount) {
          ensureActive()
          val line = TransformEngine.apply(reader.readLine(index, sourceLineIndex), transforms)
          val included = includeFilters.matches(line, includeMatchMode)
          val quickIncluded = activeQuickFilter == null || matches(activeQuickFilter, line)
          val excluded = excludeFilters.any { filter -> matches(filter, line) }

          if (included && quickIncluded && !excluded) {
            visibleSourceLineIndexes.add(sourceLineIndex)
          }
        }

        FilteredLogFileIndex(
            sourceIndex = index,
            visibleSourceLineIndexes = visibleSourceLineIndexes.toArray(),
        )
      }

  private fun matches(filter: FilterDef, line: String): Boolean =
      when (filter.type) {
        FilterType.Substring -> line.contains(filter.value, ignoreCase = !filter.caseSensitive)
      }

  private fun List<FilterDef>.matches(line: String, mode: IncludeMatchMode): Boolean =
      when {
        isEmpty() -> true
        mode == IncludeMatchMode.Any -> any { filter -> matches(filter, line) }
        else -> all { filter -> matches(filter, line) }
      }
}
