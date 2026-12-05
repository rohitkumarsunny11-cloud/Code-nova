package com.example.runtime

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.config.LanguageRegistry
import com.example.model.ExecutionRequest
import com.example.model.ExecutionResponse
import com.example.model.ExecutionStatus
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.HeaderMap
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class Judge0SubmissionRequest(
  @Json(name = "source_code") val sourceCode: String,
  @Json(name = "language_id") val languageId: Int,
  @Json(name = "stdin") val stdin: String = "",
)

@JsonClass(generateAdapter = true)
data class Judge0Status(val id: Int?, val description: String?)

@JsonClass(generateAdapter = true)
data class Judge0SubmissionResponse(
  val stdout: String?,
  val stderr: String?,
  @Json(name = "compile_output") val compileOutput: String?,
  val message: String?,
  val time: String?,
  val status: Judge0Status?,
)

interface Judge0Api {
  @POST("submissions?base64_encoded=false&wait=true")
  suspend fun submit(
    @HeaderMap headers: Map<String, String>,
    @Body body: Judge0SubmissionRequest,
  ): Judge0SubmissionResponse
}

class RemoteCompilerRuntime : RemoteExecutionRuntime {

  private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  override suspend fun execute(context: Context, request: ExecutionRequest): ExecutionResponse {
    val start = System.currentTimeMillis()
    val lang = LanguageRegistry.getById(request.languageId)
    val judge0Id = lang.judge0LanguageId
      ?: return ExecutionResponse(
        status = ExecutionStatus.UNAVAILABLE,
        stderr = "${lang.displayName} does not have a configured remote compiler ID.",
        exitCode = 1,
        durationMs = System.currentTimeMillis() - start,
        runtimeLabel = "Judge0 CE Remote",
        compilationStatus = "Unavailable",
      )

    if (!isNetworkAvailable(context)) {
      return ExecutionResponse(
        status = ExecutionStatus.UNAVAILABLE,
        stderr =
          "Offline mode detected. ${lang.displayName} requires an active network connection and Judge0 CE endpoint. " +
            "Offline-ready languages: JavaScript, HTML, CSS, and SQL.",
        exitCode = 1,
        durationMs = System.currentTimeMillis() - start,
        runtimeLabel = "Judge0 CE Remote",
        compilationStatus = "Offline",
      )
    }

    val baseUrl = normalizeBaseUrl(request.judge0BaseUrl)
    return withContext(Dispatchers.IO) {
      try {
        val client =
          OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()
        val api =
          Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(Judge0Api::class.java)

        val headers = buildMap {
          if (request.judge0ApiKey.isNotBlank()) {
            put("X-RapidAPI-Key", request.judge0ApiKey)
            put("X-Auth-Token", request.judge0ApiKey)
          }
        }

        val res =
          api.submit(
            headers = headers,
            body =
              Judge0SubmissionRequest(
                sourceCode = request.sourceCode,
                languageId = judge0Id,
                stdin = request.stdin,
              ),
          )

        val combinedError =
          listOfNotNull(res.compileOutput, res.stderr, res.message)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
        val statusDesc = res.status?.description ?: "Completed"
        val isSuccess = res.status?.id == 3 && combinedError.isEmpty()

        ExecutionResponse(
          status = if (isSuccess) ExecutionStatus.SUCCESS else ExecutionStatus.ERROR,
          stdout = res.stdout?.trimEnd().orEmpty(),
          stderr = combinedError,
          exitCode = if (isSuccess) 0 else 1,
          durationMs = System.currentTimeMillis() - start,
          runtimeLabel = "Judge0 CE ($baseUrl)",
          compilationStatus = statusDesc,
        )
      } catch (ex: Exception) {
        ExecutionResponse(
          status = ExecutionStatus.ERROR,
          stderr =
            "Remote Judge0 CE execution could not complete (${ex.message ?: "network/server error"}). " +
              "Verify your Judge0 endpoint & optional API key in Settings, or use an offline-ready language (JavaScript, HTML, CSS, SQL).",
          exitCode = 1,
          durationMs = System.currentTimeMillis() - start,
          runtimeLabel = "Judge0 CE Remote",
          compilationStatus = "Remote Request Failed",
        )
      }
    }
  }

  private fun normalizeBaseUrl(raw: String): String {
    val trimmed = raw.trim().ifBlank { "https://ce.judge0.com" }
    val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed else "https://$trimmed"
    return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
  }

  private fun isNetworkAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }
}
