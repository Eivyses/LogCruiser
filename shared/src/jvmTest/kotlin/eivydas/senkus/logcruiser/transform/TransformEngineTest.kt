package eivydas.senkus.logcruiser.transform

import eivydas.senkus.logcruiser.model.TransformDef
import eivydas.senkus.logcruiser.model.TransformType
import kotlin.test.Test
import kotlin.test.assertEquals

class TransformEngineTest {
  @Test
  fun `substring is replaced everywhere`() {
    assertEquals(
        "changed failed changed",
        apply("org failed org", listOf(transform("org", "changed"))),
    )
  }

  @Test
  fun `transforms apply in order`() {
    assertEquals("c", apply("a", listOf(transform("a", "b"), transform("b", "c"))))
  }

  @Test
  fun `matching is case insensitive by default`() {
    assertEquals("changed", apply("ORG", listOf(transform("org", "changed"))))
  }

  @Test
  fun `case sensitive matching only replaces exact case`() {
    assertEquals("ORG", apply("ORG", listOf(transform("org", "changed", caseSensitive = true))))
  }

  @Test
  fun `empty replacement deletes the substring`() {
    assertEquals("ab", apply("axb", listOf(transform("x", ""))))
  }

  @Test
  fun `disabled transforms are skipped`() {
    assertEquals("org", apply("org", listOf(transform("org", "changed", enabled = false))))
  }

  @Test
  fun `no transforms returns the line unchanged`() {
    assertEquals("line", apply("line", emptyList()))
  }

  private fun apply(line: String, transforms: List<TransformDef>): String =
      TransformEngine.apply(line, transforms)

  private fun transform(
      from: String,
      to: String,
      enabled: Boolean = true,
      caseSensitive: Boolean = false,
  ): TransformDef =
      TransformDef(
          id = "test",
          type = TransformType.Substring,
          from = from,
          to = to,
          enabled = enabled,
          caseSensitive = caseSensitive,
      )
}
