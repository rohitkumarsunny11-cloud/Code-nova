package com.example.config

import com.example.model.ExecutionAvailability
import com.example.model.LanguageConfig
import com.example.model.RuntimeType

object LanguageRegistry {

  val languages: List<LanguageConfig> =
    listOf(
      LanguageConfig(
        id = "javascript",
        displayName = "JavaScript",
        extensions = listOf("js", "mjs"),
        editorLanguageId = "javascript",
        defaultFilename = "main.js",
        runtimeType = RuntimeType.ON_DEVICE_JS,
        availability = ExecutionAvailability.OFFLINE_READY,
        judge0LanguageId = 93,
        browserSupported = true,
        offlineSupported = true,
        backendRequired = false,
        badgeCode = "JS",
        description = "Runs offline in an isolated headless WebView JavaScript sandbox with console capture and timeout protection.",
        starterCode =
          """
// CodeNova JavaScript Sandbox (Offline Ready)
function fibonacci(n) {
  const seq = [0, 1];
  for (let i = 2; i < n; i++) {
    seq.push(seq[i - 1] + seq[i - 2]);
  }
  return seq.slice(0, n);
}

const values = fibonacci(10);
console.log("CodeNova JS Engine Ready");
console.log("Fibonacci(10):", JSON.stringify(values));
console.log("Sum:", values.reduce((a, b) => a + b, 0));
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "html",
        displayName = "HTML",
        extensions = listOf("html", "htm"),
        editorLanguageId = "html",
        defaultFilename = "index.html",
        runtimeType = RuntimeType.ON_DEVICE_HTML_PREVIEW,
        availability = ExecutionAvailability.OFFLINE_READY,
        judge0LanguageId = null,
        browserSupported = true,
        offlineSupported = true,
        backendRequired = false,
        badgeCode = "HTML",
        description = "Renders live interactive web previews inside a sandboxed WebView with restricted file permissions and linked project CSS/JS.",
        starterCode =
          """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <style>
    body {
      margin: 0;
      font-family: system-ui, sans-serif;
      background: #070d1f;
      color: #e2e8f0;
      display: grid;
      place-items: center;
      min-height: 100vh;
    }
    .card {
      padding: 24px;
      border-radius: 16px;
      border: 1px solid #00e5ff55;
      background: linear-gradient(135deg, #0f172a, #171236);
      text-align: center;
      max-width: 340px;
    }
    h1 { color: #00e5ff; margin-top: 0; }
    button {
      margin-top: 12px;
      padding: 10px 18px;
      border: none;
      border-radius: 10px;
      background: #a855f7;
      color: white;
      font-weight: 600;
    }
  </style>
</head>
<body>
  <div class="card">
    <h1>CodeNova Preview</h1>
    <p id="status">Offline sandboxed HTML + CSS + JS rendering.</p>
    <button onclick="document.getElementById('status').textContent = 'Interactive click verified!'">
      Test Interaction
    </button>
  </div>
</body>
</html>
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "css",
        displayName = "CSS",
        extensions = listOf("css"),
        editorLanguageId = "css",
        defaultFilename = "styles.css",
        runtimeType = RuntimeType.ON_DEVICE_HTML_PREVIEW,
        availability = ExecutionAvailability.OFFLINE_READY,
        judge0LanguageId = null,
        browserSupported = true,
        offlineSupported = true,
        backendRequired = false,
        badgeCode = "CSS",
        description = "Live-styled offline inside the sandboxed preview panel alongside project HTML or a built-in showcase template.",
        starterCode =
          """
/* CodeNova Stylesheet (Offline Live Preview) */
:root {
  --navy: #0a1128;
  --cyan: #00e5ff;
  --purple: #a855f7;
}

body {
  background: var(--navy);
  color: #f8fafc;
  font-family: system-ui, sans-serif;
  padding: 24px;
}

.nova-badge {
  display: inline-block;
  padding: 8px 16px;
  border-radius: 999px;
  border: 1px solid var(--cyan);
  color: var(--cyan);
  box-shadow: 0 0 18px rgba(0, 229, 255, 0.25);
}
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "sql",
        displayName = "SQL",
        extensions = listOf("sql"),
        editorLanguageId = "sql",
        defaultFilename = "queries.sql",
        runtimeType = RuntimeType.ON_DEVICE_SQLITE,
        availability = ExecutionAvailability.OFFLINE_READY,
        judge0LanguageId = 82,
        browserSupported = true,
        offlineSupported = true,
        backendRequired = false,
        badgeCode = "SQL",
        description = "Executes real SQLite statements offline in an isolated in-memory database with tabular result grids.",
        starterCode =
          """
-- CodeNova In-Memory SQLite Engine (Offline Ready)
CREATE TABLE developers (
  id INTEGER PRIMARY KEY,
  name TEXT NOT NULL,
  language TEXT NOT NULL,
  stars INTEGER NOT NULL
);

INSERT INTO developers (name, language, stars) VALUES
  ('Ada Lovelace', 'Python', 98),
  ('Grace Hopper', 'C', 95),
  ('Linus Torvalds', 'C++', 99),
  ('Brendan Eich', 'JavaScript', 91);

SELECT name, language, stars
FROM developers
WHERE stars >= 92
ORDER BY stars DESC;
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "python",
        displayName = "Python",
        extensions = listOf("py"),
        editorLanguageId = "python",
        defaultFilename = "main.py",
        runtimeType = RuntimeType.REMOTE_JUDGE0,
        availability = ExecutionAvailability.ONLINE_REMOTE,
        judge0LanguageId = 71,
        browserSupported = true,
        offlineSupported = false,
        backendRequired = true,
        badgeCode = "PY",
        description = "Python 3 syntax editing offline; execution routed through the isolated Judge0 CE remote sandbox when online.",
        starterCode =
          """
# CodeNova Python 3 (Remote Judge0 CE Execution)
def greet(name: str) -> str:
    return f"Hello from CodeNova, {name}!"

squares = [n * n for n in range(1, 7)]
print(greet("Developer"))
print("Squares:", squares)
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "typescript",
        displayName = "TypeScript",
        extensions = listOf("ts", "tsx"),
        editorLanguageId = "typescript",
        defaultFilename = "index.ts",
        runtimeType = RuntimeType.REMOTE_JUDGE0,
        availability = ExecutionAvailability.ONLINE_REMOTE,
        judge0LanguageId = 74,
        browserSupported = true,
        offlineSupported = false,
        backendRequired = true,
        badgeCode = "TS",
        description = "TypeScript editing with full syntax highlighting; executes via the isolated Judge0 CE remote compiler.",
        starterCode =
          """
// CodeNova TypeScript (Remote Judge0 CE Execution)
interface WorkspaceStats {
  name: string;
  languages: number;
}

const stats: WorkspaceStats = {
  name: "CodeNova",
  languages: 12,
};

console.log(`${'$'}{stats.name} supports ${'$'}{stats.languages} languages.`);
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "c",
        displayName = "C",
        extensions = listOf("c", "h"),
        editorLanguageId = "c",
        defaultFilename = "main.c",
        runtimeType = RuntimeType.REMOTE_JUDGE0,
        availability = ExecutionAvailability.ONLINE_REMOTE,
        judge0LanguageId = 50,
        browserSupported = false,
        offlineSupported = false,
        backendRequired = true,
        badgeCode = "C",
        description = "GCC C compilation and execution via isolated Judge0 CE backend sandbox.",
        starterCode =
          """
#include <stdio.h>

int main(void) {
    int sum = 0;
    for (int i = 1; i <= 10; i++) {
        sum += i;
    }
    printf("CodeNova C Compiler -> Sum(1..10) = %d\n", sum);
    return 0;
}
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "cpp",
        displayName = "C++",
        extensions = listOf("cpp", "cc", "hpp"),
        editorLanguageId = "cpp",
        defaultFilename = "main.cpp",
        runtimeType = RuntimeType.REMOTE_JUDGE0,
        availability = ExecutionAvailability.ONLINE_REMOTE,
        judge0LanguageId = 54,
        browserSupported = false,
        offlineSupported = false,
        backendRequired = true,
        badgeCode = "C++",
        description = "Modern G++ compilation and execution via isolated Judge0 CE backend sandbox.",
        starterCode =
          """
#include <iostream>
#include <vector>

int main() {
    std::vector<int> nums = {2, 4, 8, 16, 32};
    std::cout << "CodeNova C++20 -> ";
    for (int n : nums) {
        std::cout << n << " ";
    }
    std::cout << std::endl;
    return 0;
}
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "java",
        displayName = "Java",
        extensions = listOf("java"),
        editorLanguageId = "java",
        defaultFilename = "Main.java",
        runtimeType = RuntimeType.REMOTE_JUDGE0,
        availability = ExecutionAvailability.ONLINE_REMOTE,
        judge0LanguageId = 62,
        browserSupported = false,
        offlineSupported = false,
        backendRequired = true,
        badgeCode = "JAVA",
        description = "OpenJDK Java compilation and execution via isolated Judge0 CE backend sandbox.",
        starterCode =
          """
public class Main {
    public static void main(String[] args) {
        System.out.println("CodeNova Java Runtime Ready!");
        int[] primes = {2, 3, 5, 7, 11};
        for (int p : primes) {
            System.out.print(p + " ");
        }
        System.out.println();
    }
}
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "php",
        displayName = "PHP",
        extensions = listOf("php"),
        editorLanguageId = "php",
        defaultFilename = "index.php",
        runtimeType = RuntimeType.REMOTE_JUDGE0,
        availability = ExecutionAvailability.ONLINE_REMOTE,
        judge0LanguageId = 68,
        browserSupported = false,
        offlineSupported = false,
        backendRequired = true,
        badgeCode = "PHP",
        description = "PHP CLI script execution via isolated Judge0 CE backend sandbox.",
        starterCode =
          """
<?php
${'$'}items = ["Editor", "Terminal", "SQLite", "WebView"];
echo "CodeNova PHP Stack:\n";
foreach (${'$'}items as ${'$'}idx => ${'$'}item) {
    echo (${'$'}idx + 1) . ". " . ${'$'}item . "\n";
}
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "ruby",
        displayName = "Ruby",
        extensions = listOf("rb"),
        editorLanguageId = "ruby",
        defaultFilename = "main.rb",
        runtimeType = RuntimeType.REMOTE_JUDGE0,
        availability = ExecutionAvailability.ONLINE_REMOTE,
        judge0LanguageId = 72,
        browserSupported = false,
        offlineSupported = false,
        backendRequired = true,
        badgeCode = "RB",
        description = "Ruby interpreter execution via isolated Judge0 CE backend sandbox.",
        starterCode =
          """
# CodeNova Ruby (Remote Judge0 CE Execution)
languages = %w[JavaScript HTML CSS SQL Python Ruby]
puts "CodeNova Ruby -> #{languages.join(', ')}"
          """.trimIndent(),
      ),
      LanguageConfig(
        id = "go",
        displayName = "Go",
        extensions = listOf("go"),
        editorLanguageId = "go",
        defaultFilename = "main.go",
        runtimeType = RuntimeType.REMOTE_JUDGE0,
        availability = ExecutionAvailability.ONLINE_REMOTE,
        judge0LanguageId = 60,
        browserSupported = false,
        offlineSupported = false,
        backendRequired = true,
        badgeCode = "GO",
        description = "Go compiler and runtime execution via isolated Judge0 CE backend sandbox.",
        starterCode =
          """
package main

import "fmt"

func main() {
    fmt.Println("CodeNova Go Runtime -> Code Beyond Limits.")
}
          """.trimIndent(),
      ),
    )

  private val byId = languages.associateBy { it.id }

  fun getById(id: String): LanguageConfig = byId[id.lowercase()] ?: languages.first()

  fun findByExtension(filename: String): LanguageConfig {
    val ext = filename.substringAfterLast('.', "").lowercase()
    return languages.firstOrNull { ext in it.extensions } ?: languages.first()
  }

  fun offlineLanguages(): List<LanguageConfig> = languages.filter { it.offlineSupported }

  fun remoteLanguages(): List<LanguageConfig> = languages.filter { it.backendRequired }
}
