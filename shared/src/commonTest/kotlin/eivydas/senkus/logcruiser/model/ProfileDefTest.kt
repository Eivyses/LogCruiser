package eivydas.senkus.logcruiser.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ProfileDefTest {
  @Test
  fun `filter and profile round trip through json`() {
    val filter =
        FilterDef(
            id = "filter-1",
            kind = FilterKind.Exclude,
            type = FilterType.Substring,
            value = "debug",
            enabled = false,
            caseSensitive = true,
            targetColumn = "level",
        )
    val transform =
        TransformDef(
            id = "transform-1",
            type = TransformType.Substring,
            from = "org",
            to = "changed",
            enabled = false,
            caseSensitive = true,
        )
    val profile =
        ProfileDef(
            id = "profile-1",
            name = "Production",
            filters = listOf(filter),
            includeMatchMode = IncludeMatchMode.All,
            createdAt = 1234L,
            transforms = listOf(transform),
        )

    assertEquals(filter, Json.decodeFromString<FilterDef>(Json.encodeToString(filter)))
    assertEquals(transform, Json.decodeFromString<TransformDef>(Json.encodeToString(transform)))
    assertEquals(profile, Json.decodeFromString<ProfileDef>(Json.encodeToString(profile)))
  }

  @Test
  fun `omitted optional fields use defaults`() {
    val filter =
        Json.decodeFromString<FilterDef>(
            """{"id":"filter-1","kind":"Include","type":"Substring","value":"error"}"""
        )
    val profile =
        Json.decodeFromString<ProfileDef>("""{"id":"profile-1","name":"Production","filters":[]}""")

    assertEquals(true, filter.enabled)
    assertEquals(false, filter.caseSensitive)
    assertEquals(null, filter.targetColumn)
    assertEquals(IncludeMatchMode.Any, profile.includeMatchMode)
    assertEquals(0L, profile.createdAt)
    assertEquals(emptyList(), profile.transforms)
  }
}
