package eivydas.senkus.logcruiser.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TransformDefTest {
  @Test
  fun `blank from is rejected`() {
    assertFailsWith<IllegalArgumentException> { transform(from = "") }
    assertFailsWith<IllegalArgumentException> { transform(from = "   ") }
  }

  @Test
  fun `empty to is allowed`() {
    assertEquals("", transform(from = "org", to = "").to)
  }

  @Test
  fun `matching defaults are case insensitive and enabled`() {
    val transform = transform(from = "org", to = "changed")

    assertEquals(false, transform.caseSensitive)
    assertEquals(true, transform.enabled)
  }

  private fun transform(from: String, to: String = "changed"): TransformDef =
      TransformDef(
          id = "test",
          type = TransformType.Substring,
          from = from,
          to = to,
      )
}
