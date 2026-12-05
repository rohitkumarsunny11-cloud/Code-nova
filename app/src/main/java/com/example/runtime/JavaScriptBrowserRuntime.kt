package com.example.runtime

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import com.example.model.ExecutionRequest
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class JavaScriptBrowserRuntime : JavaScriptRuntime {

  @SuppressLint("SetJavaScriptEnabled")
  override suspend fun execute(context: Context, request: ExecutionRequest): ExecutionResponse {
    val start = System.currentTimeMillis()
    val timeoutMs = request.timeoutMs.coerceIn(1500L, 15000L)

    return try {
      withTimeout(timeoutMs) {
        withContext(Dispatchers.Main) {
          val deferred = CompletableDeferred<ExecutionResponse>()
          val webView =
            try {
              WebView(context.applicationContext)
            } catch (ex: Throwable) {
              return@withContext ExecutionResponse(
                status = ExecutionStatus.UNAVAILABLE,
                stderr = "WebView JS runtime is unavailable in this environment: ${ex.message}",
                exitCode = 1,
                durationMs = System.currentTimeMillis() - start,
                runtimeLabel = "Sandboxed WebView JS",
                compilationStatus = "Runtime Unavailable",
              )
            }

          try {
            webView.settings.apply {
              javaScriptEnabled = true
              allowFileAccess = false
              allowContentAccess = false
              @Suppress("DEPRECATION")
              allowFileAccessFromFileURLs = false
              @Suppress("DEPRECATION")
              allowUniversalAccessFromFileURLs = false
              domStorageEnabled = false
              cacheMode = WebSettings.LOAD_NO_CACHE
              blockNetworkLoads = true
            }

            val logs = mutableListOf<String>()
            val errors = mutableListOf<String>()

            class JsBridge {
              @JavascriptInterface
              fun onLog(level: String, message: String) {
                if (level == "error") errors += message else logs += message
              }

              @JavascriptInterface
              fun onComplete(ok: Boolean, resultText: String) {
                if (!deferred.isCompleted) {
                  val duration = System.currentTimeMillis() - start
                  val stdout =
                    buildString {
                        if (logs.isNotEmpty()) append(logs.joinToString("\n"))
                        if (ok && resultText.isNotBlank() && resultText != "undefined") {
                          if (isNotEmpty()) append("\n")
                          append("=> $resultText")
                        }
                      }
                      .trim()
                  val stderr =
                    buildString {
                        if (errors.isNotEmpty()) append(errors.joinToString("\n"))
                        if (!ok && resultText.isNotBlank()) {
                          if (isNotEmpty()) append("\n")
                          append(resultText)
                        }
                      }
                      .trim()
                  deferred.complete(
                    ExecutionResponse(
                      status = if (ok && errors.isEmpty()) ExecutionStatus.SUCCESS else ExecutionStatus.ERROR,
                      stdout = stdout,
                      stderr = stderr,
                      exitCode = if (ok && errors.isEmpty()) 0 else 1,
                      durationMs = duration,
                      runtimeLabel = "Sandboxed WebView JS",
                      compilationStatus = if (ok) "Executed Offline" else "Runtime Exception",
                    )
                  )
                }
              }
            }

            webView.addJavascriptInterface(JsBridge(), "CodeNovaBridge")

            val escapedCode = JSONObject.quote(request.sourceCode)
            val escapedStdin = JSONObject.quote(request.stdin)
            val html =
              """
              <!DOCTYPE html>
              <html>
              <head>
                <meta http-equiv="Content-Security-Policy" content="default-src 'none'; script-src 'unsafe-inline' 'unsafe-eval';">
              </head>
              <body>
                <script>
                  (function() {
                    const fmt = (args) => Array.from(args).map(a => {
                      if (typeof a === 'object' && a !== null) {
                        try { return JSON.stringify(a); } catch (_) { return String(a); }
                      }
                      return String(a);
                    }).join(' ');
                    console.log = (...args) => CodeNovaBridge.onLog('log', fmt(args));
                    console.info = (...args) => CodeNovaBridge.onLog('info', fmt(args));
                    console.warn = (...args) => CodeNovaBridge.onLog('warn', '[warn] ' + fmt(args));
                    console.error = (...args) => CodeNovaBridge.onLog('error', fmt(args));
                    const __stdinLines = $escapedStdin.split('\n');
                    let __stdinIdx = 0;
                    function prompt(msg) {
                      if (msg) console.log(msg);
                      return __stdinIdx < __stdinLines.length ? __stdinLines[__stdinIdx++] : '';
                    }
                    try {
                      const __fn = new Function('prompt', $escapedCode);
                      const __res = __fn(prompt);
                      CodeNovaBridge.onComplete(true, __res === undefined ? 'undefined' : String(__res));
                    } catch (err) {
                      CodeNovaBridge.onComplete(false, (err && err.stack) ? String(err.stack) : String(err));
                    }
                  })();
                </script>
              </body>
              </html>
              """.trimIndent()

            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            deferred.await()
          } finally {
            webView.stopLoading()
            webView.removeJavascriptInterface("CodeNovaBridge")
            webView.destroy()
          }
        }
      }
    } catch (_: kotlinx.coroutines.TimeoutCancellationException) {
      ExecutionResponse(
        status = ExecutionStatus.TIMEOUT,
        stderr = "Execution aborted after ${timeoutMs}ms timeout limit.",
        exitCode = 124,
        durationMs = System.currentTimeMillis() - start,
        runtimeLabel = "Sandboxed WebView JS",
        compilationStatus = "Timed Out",
      )
    }
  }
}
