package com.example.runtime

import android.content.Context
import com.example.config.LanguageRegistry
import com.example.model.ExecutionRequest
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus
import com.example.model.RuntimeType

interface CodeExecutionService {
  suspend fun execute(context: Context, request: ExecutionRequest): ExecutionResponse
}

class DefaultCodeExecutionService(
  private val jsRuntime: JavaScriptRuntime = JavaScriptBrowserRuntime(),
  private val htmlRuntime: HTMLPreviewRuntime = HtmlPreviewRuntime(),
  private val sqlRuntime: SqlRuntime = SqlLocalRuntime(),
  private val remoteRuntime: RemoteExecutionRuntime = RemoteCompilerRuntime(),
  private val pythonRuntime: PythonRuntime = ModularPythonRuntime(remoteRuntime),
) : CodeExecutionService {

  override suspend fun execute(context: Context, request: ExecutionRequest): ExecutionResponse {
    val language = LanguageRegistry.getById(request.languageId)
    if (language.id == "python") {
      return pythonRuntime.execute(context, request)
    }
    return when (language.runtimeType) {
      RuntimeType.ON_DEVICE_JS -> jsRuntime.execute(context, request)
      RuntimeType.ON_DEVICE_HTML_PREVIEW -> htmlRuntime.execute(context, request)
      RuntimeType.ON_DEVICE_SQLITE -> sqlRuntime.execute(context, request)
      RuntimeType.REMOTE_JUDGE0 -> remoteRuntime.execute(context, request)
      RuntimeType.PLANNED ->
        ExecutionResponse(
          status = ExecutionStatus.UNAVAILABLE,
          stderr = "${language.displayName} execution runtime is planned and not yet integrated.",
          exitCode = 1,
          runtimeLabel = "Planned",
          compilationStatus = "Unavailable",
        )
    }
  }
}
