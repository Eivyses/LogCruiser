package eivydas.senkus.logcruiser.model

import kotlinx.serialization.Serializable

@Serializable
data class TransformDef(
    val id: String,
    val type: TransformType,
    val from: String,
    val to: String,
    val enabled: Boolean = true,
    val caseSensitive: Boolean = false,
) {
  init {
    require(from.isNotBlank()) { "Transform 'from' must not be blank" }
  }
}

@Serializable
enum class TransformType {
  Substring,
}
