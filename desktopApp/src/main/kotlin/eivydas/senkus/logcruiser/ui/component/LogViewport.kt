package eivydas.senkus.logcruiser.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import eivydas.senkus.logcruiser.find.LogMatch
import eivydas.senkus.logcruiser.index.FilteredLogFileIndex
import eivydas.senkus.logcruiser.index.OffsetLineReader
import eivydas.senkus.logcruiser.model.TransformDef
import eivydas.senkus.logcruiser.transform.TransformEngine
import eivydas.senkus.logcruiser.ui.LogCruiserPreview
import eivydas.senkus.logcruiser.ui.find.FindBarController

private val LINE_NUMBER_WIDTH = 90.dp

@Composable
fun LogViewport(
    filteredIndex: FilteredLogFileIndex,
    reader: OffsetLineReader,
    modifier: Modifier = Modifier,
    findController: FindBarController? = null,
    transforms: List<TransformDef> = emptyList(),
) {
  val horizontalScrollState = rememberScrollState()
  val listState = rememberLazyListState()

  LaunchedEffect(findController?.currentIndex) {
    val controller = findController ?: return@LaunchedEffect
    val target = controller.matches?.getOrNull(controller.currentIndex)?.filteredLineIndex
    if (target != null) listState.scrollToItem(target)
  }

  Row(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
      BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
        val viewportWidth = maxWidth
        Box(modifier = Modifier.fillMaxSize().horizontalScroll(horizontalScrollState)) {
          SelectionContainer {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxHeight(),
            ) {
              items(
                  count = filteredIndex.lineCount,
                  key = { filteredIndex.sourceLineIndexAt(it) },
              ) { filteredLineIndex ->
                // The list position is filtered; reading still needs the corresponding source line.
                val sourceLineIndex = filteredIndex.sourceLineIndexAt(filteredLineIndex)
                val activeQuery =
                    findController
                        ?.takeIf { it.isOpen && it.matches != null }
                        ?.query
                        ?.trim()
                        ?.ifBlank { null }
                val currentMatch = findController?.let { controller ->
                  controller.matches?.getOrNull(controller.currentIndex)
                }
                val lineMatch = currentMatch?.takeIf { it.sourceLineIndex == sourceLineIndex }
                val lineText =
                    TransformEngine.apply(
                        reader.readLine(filteredIndex.sourceIndex, sourceLineIndex),
                        transforms,
                    )
                LogLine(
                    lineNumber = sourceLineIndex + 1,
                    lineText = lineText,
                    horizontalScrollState = horizontalScrollState,
                    minimumTextWidth = (viewportWidth - LINE_NUMBER_WIDTH).coerceAtLeast(0.dp),
                    highlightQuery = activeQuery,
                    currentMatch = lineMatch,
                )
              }
            }
          }
        }
      }

      HorizontalScrollbar(
          adapter = rememberScrollbarAdapter(horizontalScrollState),
          style = scrollbarStyle(),
          modifier = Modifier.fillMaxWidth().height(16.dp).padding(horizontal = 5.dp),
      )
    }

    Box(modifier = Modifier.padding(horizontal = 5.dp).width(16.dp).fillMaxHeight()) {
      VerticalScrollbar(
          adapter = rememberScrollbarAdapter(listState),
          style = scrollbarStyle(),
          modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
      )
    }
  }
}

@Composable
private fun LogLine(
    lineNumber: Int,
    lineText: String,
    horizontalScrollState: ScrollState,
    minimumTextWidth: Dp = 0.dp,
    highlightQuery: String? = null,
    currentMatch: LogMatch? = null,
) {
  val highlightBackground = MaterialTheme.colorScheme.secondaryContainer
  val currentBackground = MaterialTheme.colorScheme.tertiaryContainer
  val annotatedLine =
      if (highlightQuery == null) {
        AnnotatedString(lineText)
      } else {
        buildAnnotatedString {
          var from = 0
          while (from < lineText.length) {
            val start = lineText.indexOf(highlightQuery, from, ignoreCase = true)
            if (start < 0) {
              append(lineText.substring(from))
              break
            }
            append(lineText.substring(from, start))
            pushStyle(
                SpanStyle(
                    background =
                        if (currentMatch?.start == start) currentBackground else highlightBackground
                )
            )
            append(lineText.substring(start, start + highlightQuery.length))
            pop()
            from = start + highlightQuery.length
          }
        }
      }

  Box {
    Row {
      Spacer(modifier = Modifier.requiredWidth(LINE_NUMBER_WIDTH))
      Text(
          text = annotatedLine,
          modifier =
              Modifier.layout { measurable, constraints ->
                    val minWidth =
                        (minimumTextWidth.roundToPx() + horizontalScrollState.value).coerceIn(
                            constraints.minWidth,
                            constraints.maxWidth,
                        )
                    val placeable = measurable.measure(constraints.copy(minWidth = minWidth))
                    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
                  }
                  .padding(start = 4.dp),
          fontFamily = FontFamily.Monospace,
          maxLines = 1,
          softWrap = false,
      )
    }
    Row(
        modifier =
            Modifier.offset { IntOffset(x = horizontalScrollState.value, y = 0) }
                .background(MaterialTheme.colorScheme.background),
    ) {
      Box(
          modifier = Modifier.requiredWidth(LINE_NUMBER_WIDTH).padding(start = 4.dp, end = 12.dp),
          contentAlignment = Alignment.CenterEnd,
      ) {
        DisableSelection {
          Text(
              text = "%8d".format(lineNumber),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontFamily = FontFamily.Monospace,
              maxLines = 1,
              softWrap = false,
          )
        }
      }
      VerticalDivider(
          color = MaterialTheme.colorScheme.outlineVariant,
          thickness = 1.dp,
          modifier = Modifier.fillMaxHeight(),
      )
    }
  }
}

@Composable
private fun scrollbarStyle(): ScrollbarStyle {
  val background = MaterialTheme.colorScheme.background
  val isDark = (background.red + background.green + background.blue) / 3f < 0.5f
  val color = if (isDark) Color.White else Color.Black
  return ScrollbarStyle(
      minimalHeight = 16.dp,
      thickness = 12.dp,
      shape = RoundedCornerShape(4.dp),
      hoverDurationMillis = 300,
      unhoverColor = color.copy(alpha = 0.12f),
      hoverColor = color.copy(alpha = 0.50f),
  )
}

@Preview(name = "Dark Mode")
@Preview(name = "Light Mode")
@Composable
private fun PreviewLogLinesLight() {
  LogCruiserPreview(isDark = false) {
    PreviewLogLines()
  }
}

@Preview
@Composable
private fun PreviewLogLinesDark() {
  LogCruiserPreview(isDark = true) {
    PreviewLogLines()
  }
}

@Composable
private fun PreviewLogLines() {
  val verticalScrollState = rememberScrollState()
  val horizontalScrollState = rememberScrollState()
  Column(Modifier.verticalScroll(state = verticalScrollState)) {
    LogLine(
        lineNumber = 1,
        lineText = "[2024-01-15 10:30:45] [INFO] Application started successfully",
        horizontalScrollState = horizontalScrollState,
    )
    LogLine(
        lineNumber = 2,
        lineText = "[2024-01-15 10:30:46] [DEBUG] Loading configuration from /etc/app/config.yaml",
        horizontalScrollState = horizontalScrollState,
    )
    LogLine(
        lineNumber = 3,
        lineText = "[2024-01-15 10:30:47] [WARN] Connection pool usage is at 75%",
        horizontalScrollState = horizontalScrollState,
    )
    LogLine(
        lineNumber = 1234567,
        lineText = "[2024-01-15 10:30:48] [ERROR] Failed to process request: timeout after 30s",
        horizontalScrollState = horizontalScrollState,
    )
  }
}
