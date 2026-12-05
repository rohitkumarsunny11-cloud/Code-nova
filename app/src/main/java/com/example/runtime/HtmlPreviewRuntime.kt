package com.example.runtime

import android.content.Context
import com.example.model.ExecutionRequest
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus

class HtmlPreviewRuntime : HTMLPreviewRuntime {

  override suspend fun execute(context: Context, request: ExecutionRequest): ExecutionResponse {
    val start = System.currentTimeMillis()
    val cssBlocks =
      request.relatedFiles
        .filterKeys { it.endsWith(".css", ignoreCase = true) }
        .values
        .joinToString("\n")
    val jsBlocks =
      request.relatedFiles
        .filterKeys { it.endsWith(".js", ignoreCase = true) }
        .values
        .joinToString("\n")

    val previewDocument =
      if (request.languageId == "css") {
        """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="UTF-8" />
          <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; img-src data:;">
          <style>${request.sourceCode}</style>
        </head>
        <body>
          <div class="nova-badge">CodeNova CSS Preview</div>
          <h2>Live Stylesheet Showcase</h2>
          <p>Edit CSS rules in the editor and tap Run to update this sandboxed preview.</p>
          <button type="button">Primary Action</button>
        </body>
        </html>
        """.trimIndent()
      } else {
        injectAssetsAndCsp(request.sourceCode, cssBlocks, jsBlocks)
      }

    return ExecutionResponse(
      status = ExecutionStatus.SUCCESS,
      stdout = "Live sandboxed preview rendered (${previewDocument.length} bytes).",
      exitCode = 0,
      durationMs = System.currentTimeMillis() - start,
      htmlPreviewContent = previewDocument,
      runtimeLabel = "Sandboxed HTML/CSS Preview",
      compilationStatus = "Preview Ready",
    )
  }

  private fun injectAssetsAndCsp(html: String, css: String, js: String): String {
    val cspMeta =
      """<meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; img-src data:;">"""
    val styleTag = if (css.isNotBlank()) "<style>$css</style>" else ""
    val scriptTag = if (js.isNotBlank()) "<script>$js</script>" else ""

    return when {
      html.contains("</head>", ignoreCase = true) ->
        html
          .replaceFirst("</head>", "$cspMeta\n$styleTag\n</head>", ignoreCase = true)
          .let { bodyHtml ->
            if (scriptTag.isNotBlank() && bodyHtml.contains("</body>", ignoreCase = true)) {
              bodyHtml.replaceFirst("</body>", "$scriptTag\n</body>", ignoreCase = true)
            } else {
              bodyHtml + scriptTag
            }
          }
      else ->
        """
        <!DOCTYPE html>
        <html>
        <head>$cspMeta $styleTag</head>
        <body>$html $scriptTag</body>
        </html>
        """.trimIndent()
    }
  }
}
