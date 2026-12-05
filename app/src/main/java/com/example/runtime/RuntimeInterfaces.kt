package com.example.runtime

import android.content.Context
import com.example.model.ExecutionRequest
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus

interface PythonRuntime : CodeExecutionRuntime {
  val isLocalPythonBundled: Boolean
}

interface JavaScriptRuntime : CodeExecutionRuntime

interface RemoteExecutionRuntime : CodeExecutionRuntime

interface HTMLPreviewRuntime : CodeExecutionRuntime

interface SqlRuntime : CodeExecutionRuntime

/**
 * Modular Python runtime adapter.
 * Local embedded Python (e.g. Chaquopy/Pyodide WASM module) is prepared as a separate
 * future module; until bundled, execution safely routes through the isolated remote
 * Judge0 CE sandbox when online and returns an honest unavailable diagnostic offline.
 */
class ModularPythonRuntime(
  private val remoteFallback: RemoteExecutionRuntime,
) : PythonRuntime {

  override val isLocalPythonBundled: Boolean = false

  override suspend fun execute(context: Context, request: ExecutionRequest): ExecutionResponse {
    if (isLocalPythonBundled) {
      return ExecutionResponse(
        status = ExecutionStatus.UNAVAILABLE,
        stderr = "Local Python runtime module is not initialized.",
        exitCode = 1,
        runtimeLabel = "Local Python Module",
        compilationStatus = "Module Missing",
      )
    }
    return remoteFallback.execute(context, request)
  }
}
