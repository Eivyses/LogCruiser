package eivydas.senkus.logcruiser.transform

import eivydas.senkus.logcruiser.model.TransformDef
import eivydas.senkus.logcruiser.model.TransformType

object TransformEngine {
  fun apply(line: String, transforms: List<TransformDef>): String {
    var result = line
    for (transform in transforms) {
      if (!transform.enabled) continue
      result =
          when (transform.type) {
            TransformType.Substring ->
                result.replace(transform.from, transform.to, ignoreCase = !transform.caseSensitive)
          }
    }
    return result
  }
}
