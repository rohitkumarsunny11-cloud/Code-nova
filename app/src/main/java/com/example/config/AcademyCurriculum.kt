package com.example.config

import com.example.model.LearningLesson
import com.example.model.LearningTrack

object AcademyCurriculum {

  val tracks: List<LearningTrack> =
    listOf(
      LearningTrack(
        id = "track_js",
        title = "JavaScript Core",
        subtitle = "Master functions, arrays, and algorithms directly in the offline sandbox.",
        languageId = "javascript",
        lessons =
          listOf(
            LearningLesson(
              id = "js_1",
              trackId = "track_js",
              title = "Variables, Functions & Arrow Syntax",
              summary = "Write clean pure functions and print structured output.",
              durationMinutes = 8,
              difficulty = "Beginner",
              languageId = "javascript",
              explanation =
                "Modern JavaScript uses const by default for bindings that do not change and let for mutable counters. Arrow functions offer concise syntax for array transforms like map and filter.",
              keyConcepts = listOf("const vs let", "Arrow functions", "Template literals"),
              starterCode =
                """
const formatScore = (name, score) => `${'$'}{name}: ${'$'}{score} pts`;
const players = [
  { name: "Nova", score: 94 },
  { name: "Orion", score: 88 },
  { name: "Lyra", score: 99 },
];

players
  .filter(p => p.score >= 90)
  .map(p => formatScore(p.name, p.score))
  .forEach(line => console.log(line));
                """.trimIndent(),
              challengePrompt = "Lower the threshold to 85 and sort players from highest to lowest score.",
            ),
            LearningLesson(
              id = "js_2",
              trackId = "track_js",
              title = "Async Data & Reductions",
              summary = "Aggregate nested collections using reduce and Map.",
              durationMinutes = 12,
              difficulty = "Intermediate",
              languageId = "javascript",
              explanation =
                "Array.prototype.reduce folds an array into a summary object or total without mutating external state.",
              keyConcepts = listOf("Array.reduce", "Object grouping", "Immutability"),
              starterCode =
                """
const commits = [
  { author: "maya", lines: 42 },
  { author: "alex", lines: 18 },
  { author: "maya", lines: 33 },
];

const totals = commits.reduce((acc, item) => {
  acc[item.author] = (acc[item.author] || 0) + item.lines;
  return acc;
}, {});

console.log("Commit lines by author:", JSON.stringify(totals));
                """.trimIndent(),
              challengePrompt = "Add a third contributor and compute the combined total across all authors.",
            ),
          ),
      ),
      LearningTrack(
        id = "track_web",
        title = "HTML & CSS Layout Lab",
        subtitle = "Build responsive cards and interactive components with live offline preview.",
        languageId = "html",
        lessons =
          listOf(
            LearningLesson(
              id = "html_1",
              trackId = "track_web",
              title = "Flexbox & Grid Cards",
              summary = "Create a high-contrast developer card with CSS Grid.",
              durationMinutes = 10,
              difficulty = "Beginner",
              languageId = "html",
              explanation =
                "CSS Grid and Flexbox let you center and align responsive cards without hardcoded pixel widths.",
              keyConcepts = listOf("display: grid", "gap spacing", "Custom properties"),
              starterCode =
                """
<!DOCTYPE html>
<html>
<head>
  <style>
    body { margin: 0; padding: 24px; background: #070d1f; color: #f8fafc; font-family: system-ui; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 12px; }
    .tile { background: #111b3a; border: 1px solid #00e5ff44; border-radius: 12px; padding: 16px; }
    .tag { color: #00e5ff; font-size: 12px; font-weight: 700; }
  </style>
</head>
<body>
  <div class="grid">
    <div class="tile"><div class="tag">01</div><h3>Editor</h3><p>Syntax highlighting</p></div>
    <div class="tile"><div class="tag">02</div><h3>Preview</h3><p>Sandboxed WebView</p></div>
  </div>
</body>
</html>
                """.trimIndent(),
              challengePrompt = "Add a third tile styled with an electric purple (#a855f7) accent border.",
            ),
          ),
      ),
      LearningTrack(
        id = "track_sql",
        title = "SQL & Relational Queries",
        subtitle = "Query real tables, joins, and aggregations offline with SQLite.",
        languageId = "sql",
        lessons =
          listOf(
            LearningLesson(
              id = "sql_1",
              trackId = "track_sql",
              title = "Joins & Aggregations",
              summary = "Join projects with tasks and count open items.",
              durationMinutes = 10,
              difficulty = "Beginner",
              languageId = "sql",
              explanation =
                "JOIN combines rows from related tables using a shared key, while GROUP BY + COUNT summarizes metrics per group.",
              keyConcepts = listOf("INNER JOIN", "GROUP BY", "ORDER BY"),
              starterCode =
                """
CREATE TABLE projects (id INTEGER PRIMARY KEY, title TEXT);
CREATE TABLE tasks (id INTEGER PRIMARY KEY, project_id INTEGER, done INTEGER);

INSERT INTO projects VALUES (1, 'CodeNova Mobile'), (2, 'SQL Sandbox');
INSERT INTO tasks VALUES (1, 1, 1), (2, 1, 0), (3, 2, 1), (4, 2, 1);

SELECT p.title, COUNT(t.id) AS total_tasks, SUM(t.done) AS completed
FROM projects p
LEFT JOIN tasks t ON p.id = t.project_id
GROUP BY p.id
ORDER BY completed DESC;
                """.trimIndent(),
              challengePrompt = "Filter to only show projects that have at least 2 completed tasks using HAVING.",
            ),
          ),
      ),
      LearningTrack(
        id = "track_python",
        title = "Python Foundations",
        subtitle = "Clean algorithmic patterns ready for Judge0 CE remote execution.",
        languageId = "python",
        lessons =
          listOf(
            LearningLesson(
              id = "py_1",
              trackId = "track_python",
              title = "Comprehensions & Dictionaries",
              summary = "Transform lists and build frequency maps idiomatically.",
              durationMinutes = 10,
              difficulty = "Beginner",
              languageId = "python",
              explanation =
                "Python comprehensions replace verbose loops with readable expressions that construct lists and dicts in a single pass.",
              keyConcepts = listOf("List comprehension", "dict.get", "f-strings"),
              starterCode =
                """
words = ["nova", "code", "nova", "ide", "code", "nova"]
counts = {}
for w in words:
    counts[w] = counts.get(w, 0) + 1

ranked = sorted(counts.items(), key=lambda pair: pair[1], reverse=True)
print("Word frequency:", ranked)
                """.trimIndent(),
              challengePrompt = "Print only words that appear more than once.",
            ),
          ),
      ),
    )
}
